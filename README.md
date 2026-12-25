# AI Spending Circuit Breaker

A small Java program that stops AI agents from overspending.

## What it does
Before each request reaches the AI, it checks:
- Is the agent paused?
- Is the question too long?
- Is the agent repeating itself or asking too fast?
- Does the agent have money left?

## How to run
You need Java 21 or newer.

    java app.java

## Current status
This version runs on a laptop with a fake AI and made-up costs.

## Planned
AWS Lambda, DynamoDB, API Gateway, Bedrock and SNS.
