import java.util.Map;
import software.amazon.awssdk.services.dynamodb.model.*;

public class Unpause{
    public String handleRequest(Map<String,String> input){
        String agent = input.get("agent");
        if(agent == null) return "Rejected: send agent";

        try{
            Guard.db.updateItem(UpdateItemRequest.builder()
            .tableName("agents")
            .key(Map.of("name",AttributeValue.fromS(agent)))
            .updateExpression("SET #p = :no, #r = :zero, lastPrompt = :empty ADD pageVersion :one")
            .conditionExpression("#p = :yes")
            .expressionAttributeNames(Map.of("#p","paused", "#r","repeats"))
            .expressionAttributeValues(Map.of(":yes",AttributeValue.fromBool(true),":no",AttributeValue.fromBool(false),":zero",AttributeValue.fromN("0"),":empty",AttributeValue.fromS(""),":one",AttributeValue.fromN("1"))).build());
            return "Unpaused: " + agent;
        } catch(ConditionalCheckFailedException e){
            return "Not paused or no such agent: " + agent;
        }
    }
}