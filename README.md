# AI Spending Circuit Breaker

A serverless guard that limits how often AI agents can ask questions, and pauses an agent that gets stuck in a loop.

The AI reply is **simulated**, so no model is called and no model costs are incurred.

## Why

Apps built on AI models usually pay per request. A buggy agent that repeats itself can keep spending until someone notices. This guard checks each request first.

## Architecture

```mermaid
flowchart LR
    A[Test event / tester Lambda] --> G[Guard Lambda]
    G <--> D[(DynamoDB: agents)]
    G --> S[SNS: email alert]
    O[Owner] --> U[unpause Lambda]
    U --> D
```

## Features

- Each agent can have **3 questions answered** in total.
- The same prompt **3 times in a row** pauses that agent. Other agents keep working.
- An **email alert** is sent when an agent is paused.
- A separate `unpause` function lifts a pause without resetting the question count.
- Conditional writes with up to 5 attempts stop parallel requests from overwriting each other.

## Test results

10 parallel requests were sent to one agent with a limit of 3. Three were answered (questions 1, 2 and 3) and the rest were blocked.

## Built with

Java 21, AWS Lambda, DynamoDB, SNS, IAM, Maven. The test script is in Python.

## Setup

1. Create a DynamoDB table `agents` with partition key `name` (String).
2. Create an SNS topic, subscribe your email and confirm it.
3. Build the jar: `mvn clean package`
4. Create two Java 21 Lambda functions, upload `target/guard-1.0.jar` to both and set a 30 second timeout.

| Function | Handler |
|---|---|
| `Guard` | `Guard::handleRequest` |
| `unpause` | `Unpause::handleRequest` |

5. Allow both roles `dynamodb:GetItem`, `PutItem` and `UpdateItem` on the table.
6. On `Guard`, set the environment variable `TOPIC_ARN` and allow `sns:Publish` on that topic.
7. Test `Guard` with `{ "agent": "demo-bot", "prompt": "hello" }`. The third identical request pauses it.

`tester.py` runs the parallel test from its own Python Lambda, which needs `lambda:InvokeFunction` on `Guard`.

## Local prototype

`App.java` is an earlier in-memory version with extra checks (prompt length and calls per minute) that are not yet in the Lambda version. Run it with `java App.java`.

## Known limitations

- No API Gateway yet, so outside apps cannot call the guard.
- The limit counts questions, not rupees or tokens, and does not reset daily.
- Loop detection only catches identical prompts.
- The agent name is taken from the request and is not authenticated.
- The last prompt is stored in DynamoDB as plain text.
- If an email alert fails, it is only logged.

## Next steps

API Gateway with authentication, a real model through Amazon Bedrock, cost-based budgets and infrastructure as code with AWS SAM.