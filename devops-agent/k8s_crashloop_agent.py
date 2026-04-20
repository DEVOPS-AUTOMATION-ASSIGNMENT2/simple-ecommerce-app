from __future__ import annotations

import argparse
import subprocess
from pathlib import Path
from typing import Dict, List, Optional, TypedDict

from langgraph.graph import END, StateGraph


class AgentState(TypedDict, total=False):
    namespace: str
    sample_path: Optional[str]
    planning: List[str]
    tool_calls: List[str]
    pod_status_output: str
    log_output: str
    evidence: List[str]
    classification: str
    fix: str
    reflection: str
    final_answer: str


def run_command(command: List[str]) -> str:
    completed = subprocess.run(command, capture_output=True, text=True, check=False)
    output = (completed.stdout or "") + (completed.stderr or "")
    return output.strip()


def extract_services_from_pods(pod_output: str) -> List[str]:
    services = []
    for line in pod_output.splitlines():
      if "CrashLoopBackOff" not in line:
        continue
      pod_name = line.split()[0]
      if "-" in pod_name:
        service_name = "-".join(pod_name.split("-")[:-2])
        if service_name and service_name not in services:
          services.append(service_name)
    return services


def classify_issue(text: str) -> Dict[str, str]:
    lowered = text.lower()

    if "password authentication failed" in lowered:
        return {
            "classification": "Database authentication failure",
            "fix": "Update the Kubernetes secret with the correct database username/password, then restart the deployment.",
        }
    if "imagepullbackoff" in lowered or "errimagepull" in lowered:
        return {
            "classification": "Container image pull failure",
            "fix": "Check the image name, tag, registry access, and imagePullSecrets.",
        }
    if "connection refused" in lowered:
        return {
            "classification": "Service or database connection refused",
            "fix": "Verify the target host/port, confirm the dependency is running, and confirm network access from the pod.",
        }
    if "oomkilled" in lowered or "outofmemory" in lowered:
        return {
            "classification": "Out of memory condition",
            "fix": "Increase memory limits/requests or reduce the application memory footprint.",
        }
    if "address already in use" in lowered or "port already in use" in lowered:
        return {
            "classification": "Port binding conflict",
            "fix": "Change the application port or remove the conflicting process/configuration.",
        }

    return {
        "classification": "Unknown CrashLoopBackOff cause",
        "fix": "Inspect logs, describe the pod, and verify app configuration, secrets, and dependent services.",
    }


def planning_node(state: AgentState) -> AgentState:
    return {
        "planning": [
            f"Check pod status in namespace {state['namespace']}",
            "If CrashLoopBackOff exists, inspect logs from the affected deployment",
            "Classify the likely root cause and recommend the most direct fix",
        ]
    }


def tool_node(state: AgentState) -> AgentState:
    tool_calls: List[str] = []

    if state.get("sample_path"):
        sample_text = Path(state["sample_path"]).read_text()
        tool_calls.append(f"Loaded sample file: {state['sample_path']}")
        return {
            "tool_calls": tool_calls,
            "pod_status_output": sample_text,
            "log_output": sample_text,
        }

    namespace = state["namespace"]
    pod_output = run_command(["kubectl", "get", "pods", "-n", namespace])
    tool_calls.append(f"Ran: kubectl get pods -n {namespace}")

    services = extract_services_from_pods(pod_output)
    log_chunks = []
    for service in services:
        log_output = run_command(["kubectl", "logs", f"deployment/{service}", "-n", namespace, "--tail=80"])
        tool_calls.append(f"Ran: kubectl logs deployment/{service} -n {namespace} --tail=80")
        log_chunks.append(f"=== Logs for {service} ===\n{log_output}")

    return {
        "tool_calls": tool_calls,
        "pod_status_output": pod_output,
        "log_output": "\n\n".join(log_chunks),
    }


def reflection_node(state: AgentState) -> AgentState:
    combined = f"{state.get('pod_status_output', '')}\n{state.get('log_output', '')}"
    result = classify_issue(combined)

    evidence = []
    if "CrashLoopBackOff" in combined:
        evidence.append("Pod status shows CrashLoopBackOff.")
    if "password authentication failed" in combined.lower():
        evidence.append("Logs explicitly show password authentication failed.")
    if "imagepullbackoff" in combined.lower() or "errimagepull" in combined.lower():
        evidence.append("Pod status includes image pull failure.")

    reflection = (
        "The evidence is strong because the logs contain a direct failure message."
        if evidence
        else "The evidence is weak, so the recommendation is more generic."
    )

    return {
        "evidence": evidence,
        "classification": result["classification"],
        "fix": result["fix"],
        "reflection": reflection,
    }


def final_node(state: AgentState) -> AgentState:
    planning_text = "\n".join(f"- {step}" for step in state.get("planning", []))
    tool_text = "\n".join(f"- {call}" for call in state.get("tool_calls", []))
    evidence_text = "\n".join(f"- {item}" for item in state.get("evidence", [])) or "- No strong evidence found."

    final_answer = (
        "=== Planning ===\n"
        f"{planning_text}\n\n"
        "=== Tool Call ===\n"
        f"{tool_text}\n\n"
        "=== Self-Reflection ===\n"
        f"{state.get('reflection', '')}\n"
        f"{evidence_text}\n\n"
        "=== Final Answer ===\n"
        f"Root cause: {state.get('classification', 'Unknown')}\n"
        f"Suggested fix: {state.get('fix', 'Inspect the deployment more closely.')}"
    )
    return {"final_answer": final_answer}


def build_graph():
    graph = StateGraph(AgentState)
    graph.add_node("plan", planning_node)
    graph.add_node("tool", tool_node)
    graph.add_node("reflect", reflection_node)
    graph.add_node("final", final_node)

    graph.set_entry_point("plan")
    graph.add_edge("plan", "tool")
    graph.add_edge("tool", "reflect")
    graph.add_edge("reflect", "final")
    graph.add_edge("final", END)
    return graph.compile()


def main() -> None:
    parser = argparse.ArgumentParser(description="Demo DevOps AI agent for CrashLoopBackOff analysis.")
    parser.add_argument("--namespace", default="ecommerce", help="Kubernetes namespace to inspect.")
    parser.add_argument("--sample", help="Optional path to a sample log file for offline demo.")
    args = parser.parse_args()

    app = build_graph()
    result = app.invoke(
        {
            "namespace": args.namespace,
            "sample_path": args.sample,
        }
    )
    print(result["final_answer"])


if __name__ == "__main__":
    main()
