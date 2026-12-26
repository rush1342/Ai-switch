import java.util.Map;

import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;
import software.amazon.awssdk.services.dynamodb.model.*;


public class Guard{
    static final DynamoDbClient db = DynamoDbClient.builder()
    .httpClient(UrlConnectionHttpClient.create()).build();

    public String handleRequest(Map<String,String> input){
        String agent = input.get("agent");


        var result = db.updateItem(UpdateItemRequest.builder()
                .tableName("agents")
                .key(Map.of("name", AttributeValue.fromS(agent)))
                .updateExpression("ADD askCount :one")
                .expressionAttributeValues(Map.of(":one", AttributeValue.fromN("1")))
                .returnValues(ReturnValue.UPDATED_NEW)
                .build());
        int count = Integer.parseInt(result.attributes().get("askCount").n());

        if (count > 3){
            return "BLOCKED: " + agent + "reaached the limit of 3 questions ";
        }

        return "ANSWERED: question" + count + "has used all 3 questions";

    }
}
    