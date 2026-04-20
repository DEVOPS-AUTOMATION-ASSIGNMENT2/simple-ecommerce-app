DevOps AI Agent Demo

This is a small Python based DevOps AI agent built with LangGraph.

It performs one task:

  inspect Kubernetes pod status and suggest a fix for  CrashLoopBackOff 

The workflow is intentionally simple for demo use. It always shows:

1.  Planning 
2.  Tool Call 
3.  Self Reflection 
4.  Final Answer 

  Files

   k8s_crashloop_agent.py : main agent
   requirements.txt : Python dependency
   samples/crashloop_auth_failure.txt : sample log for demo

  Install


    cd /Users/playground/Desktop/SE_PROJECTS/assignment2/simple ecommerce app/devops agent
    python3  m venv .venv
    source .venv/bin/activate
    pip install  r requirements.txt
 

  Demo With Sample File


    python3 k8s_crashloop_agent.py   sample samples/crashloop_auth_failure.txt
 

  Demo With Live Kubernetes

remove the below from k8s/customer-service.yaml, k8s/inventory-service.yaml or k8s/order-service.yaml

    imagePullPolicy: IfNotPresent

set a bad db host

    kubectl patch configmap ecommerce-config -n ecommerce --type='json' \
    -p='[{"op":"replace","path":"/data/CUSTOMER_DB_URL","value":"jdbc:postgresql://bad-host:5433/customerdb"}]'

and restart the service

    kubectl rollout restart deployment/customer-service -n ecommerce

then run the agent

    python3 k8s_crashloop_agent.py   namespace ecommerce
 

The live mode runs:

    kubectl get pods  n <namespace> 
    kubectl logs deployment/<service>  n <namespace>   tail=80 

  What the agent detects

It currently recognizes a few common failure patterns:

  database authentication failure
  image pull failure
  connection refused
  out of memory
  port binding issue


Example Output
=== Planning ===
  Check pod status in namespace ecommerce
  If CrashLoopBackOff exists, inspect logs
  Classify likely root cause and recommend fix

=== Tool Call ===
Ran: kubectl get pods  n ecommerce
Ran: kubectl logs deployment/customer service  n ecommerce   tail=80

=== Self Reflection ===
The evidence is strong because the logs explicitly show password authentication failed.

=== Final Answer ===
Root cause: Database authentication failure
Suggested fix: Update Kubernetes secret with the correct PostgreSQL password and restart the deployment.
 
