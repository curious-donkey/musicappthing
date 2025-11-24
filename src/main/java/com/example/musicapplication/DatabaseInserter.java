package com.example.musicapplication;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeAction;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.AttributeValueUpdate;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;

public class DatabaseInserter {

    //this class is for communicating with DynamoDB
    private final String userName;
    private final String password;
    private String email;
    private URI defaultFilePath;
    

public DatabaseInserter(String userName, String password) {
    this.userName = userName;
    this.password = password;
    //this is for validating the current user given how the table is to be structured
    }


public DatabaseInserter(String userName, String password, String email, URI defaultFilePath) {
    this.userName = userName;
    this.password = password;
    this.email = email;
    this.defaultFilePath = defaultFilePath;
    //this one is for making an object for pulling stuff down to local storage
}




protected void writeNewUserToDatabase(){
//specifically for registering a new user
    
    DynamoDbClient ddb = DynamoDbClient.create();
    
    HashMap<String,AttributeValue> itemValues = new HashMap<>();
    itemValues.put("username", AttributeValue.builder().s(userName).build());
    itemValues.put("password", AttributeValue.builder().s(password).build());
    itemValues.put("email", AttributeValue.builder().s(email).build());
    itemValues.put("defaultFilePath", AttributeValue.builder().s(defaultFilePath.toString()).build());


    putItemInTable(ddb, "users", itemValues);
}


private static void putItemInTable(DynamoDbClient ddb, String tableName, HashMap<String, AttributeValue> itemValues){

       

        // Add all content to the table
        

        PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(itemValues)
                .build();

        try {
            ddb.putItem(request);
            System.out.println(tableName +" was successfully updated");

        } catch (ResourceNotFoundException e) {
            System.err.format("Error: The Amazon DynamoDB table \"%s\" can't be found.%n", tableName);
            System.err.println("Be sure that it exists and that you've typed its name correctly!");
            System.exit(1);
        } catch (DynamoDbException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }



    }





public void updateTableItem(DynamoDbClient ddb, String tableName, String key, Map<String, AttributeValue> keyVal, String name, AttributeValue updateVal)
            
            {

        HashMap<String, AttributeValue> itemKey = new HashMap<>();
        itemKey.put(key, AttributeValue.builder()
                .m(keyVal)
                .build());

        HashMap<String, AttributeValueUpdate> updatedValues = new HashMap<>();
               

        
        updatedValues.put(name, AttributeValueUpdate.builder()
                .value(updateVal)
                .action(AttributeAction.PUT)
                .build());

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(tableName)
                .key(itemKey)
                .attributeUpdates(updatedValues)
                .build();

        try {
            ddb.updateItem(request);
        } catch (DynamoDbException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
        System.out.println("The Amazon DynamoDB table was updated!");
    }












}











