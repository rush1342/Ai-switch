import json, boto3
from concurrent.futures import ThreadPoolExecutor

client = boto3.client('lambda')

def ask(i):
    r = client.invoke(FunctionName='Guard',
        Payload=json.dumps({"agent": "rush-bot", "prompt": f"question {i}"}))
    return r['Payload'].read().decode()

def lambda_handler(event, context):
    with ThreadPoolExecutor(10) as pool:
        return list(pool.map(ask, range(10)))