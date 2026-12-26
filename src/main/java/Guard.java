import java.util.Map;

import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.dynamodb.model.*;


public class Guard{
    static final SnsClient sns = SnsClient.builder().httpClient(UrlConnectionHttpClient.create()).build();
    static final DynamoDbClient db = DynamoDbClient.builder()
    .httpClient(UrlConnectionHttpClient.create()).build();

    public String handleRequest(Map<String,String> input){
        String agent = input.get("agent");
        String prompt = input.get("prompt");
        if(agent == null || prompt == null) return "Rejected: send agent and prompt";
        for(int attempt = 0; attempt < 5; attempt++){
        var page = db.getItem(GetItemRequest.builder().tableName("agents").key(Map.of("name",AttributeValue.fromS(agent))).consistentRead(true).build()).item();
        int count = Integer.parseInt(page.getOrDefault("askCount", AttributeValue.fromN("0")).n());
        int repeats = Integer.parseInt(page.getOrDefault("repeats", AttributeValue.fromN("0")).n());
        String lastPrompt = page.getOrDefault("lastPrompt",AttributeValue.fromS("")).s();
        Boolean paused = page.getOrDefault("paused", AttributeValue.fromBool(false)).bool();
        int version = Integer.parseInt(page.getOrDefault("pageVersion", AttributeValue.fromN("0")).n());

        if(paused) return "Paused: waiting to be unpaused";
        repeats = prompt.equals(lastPrompt) ? repeats + 1 : 1;
        String answer;

        if(repeats >= 3){
            paused = true;
            answer = "Paused: same question 3 times";
        } else if (count >=3){
            answer = "Blocked: limit of 3 questions reached";
        }else{
            count++;
            answer = "Answered: question " + count +"of 3 (pretend AI reply)";
        }

        var save = PutItemRequest.builder().tableName("agents").item(Map.of("name", AttributeValue.fromS(agent),"askCount",AttributeValue.fromN(String.valueOf(count)),"repeats",AttributeValue.fromN(String.valueOf(repeats)),"lastPrompt", AttributeValue.fromS(prompt), "paused", AttributeValue.fromBool(paused), "pageVersion", AttributeValue.fromN(String.valueOf(version + 1))));
    

       if(version == 0){
        save.conditionExpression("attribute_not_exists(pageVersion)");
        }else{
            save.conditionExpression("pageVersion = :v").expressionAttributeValues(Map.of(":v",AttributeValue.fromN(String.valueOf(version))));
        }
        try{
            db.putItem(save.build());
            if (paused){
                try{
                    sns.publish(r -> r.topicArn(System.getenv("TOPIC_ARN")).subject("Guard paused and agent").message((agent + "repeated the same prompt 3 times.")));
                } catch(Exception e){
                    System.out.println("Alert Failed: " + e.getMessage());
                }
            }
            return answer;
         } catch(ConditionalCheckFailedException e){

    }
}
    return "Blocked: too busy, try again";
      
    }
}
    