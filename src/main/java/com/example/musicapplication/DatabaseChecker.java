package com.example.musicapplication;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;



public class DatabaseChecker {
    private final String username;
    private final String password;
    //this class is for communicating with DynamoDB
    

public DatabaseChecker(String username, String password) {
    this.username = username;
    this.password = password;
    //this is for validating the current user given how the table is to be structured
    }

protected Map<String,AttributeValue> getMusicLists(){
    Region region = Region.US_EAST_1; 
    DynamoDbClient ddb = DynamoDbClient.builder().region(region).build();
    Map<String,AttributeValue> thing = new HashMap<>(); 
    return getDynamoDBItem(ddb, "PlayLists", "Username", username, "Password", password, thing);
    //for grabbing the list of playlists
}

protected Map<String,AttributeValue> getMusicList(String playlistName){
    Region region = Region.US_EAST_1;
    DynamoDbClient ddb = DynamoDbClient.builder().region(region).build();
    return getDynamoDBItem(ddb, "playlistholder", username, playlistName);
    //for grabbing a specific playlist
}

protected URI getDefaultFilePathURI (String username){
    Region region = Region.US_EAST_1;
    DynamoDbClient ddb = DynamoDbClient.builder().region(region).build();
    Map<String, AttributeValue> thing = getDynamoDBItem(ddb, "URITable", "username", username);
    String uriString = thing.get("URI").s();
    return URI.create(uriString);
}




   
protected int checkAccount() {
    // Logic for user login

    if (username == null || password == null) {
        return 1;
    }
    else {return referenceDataBase(username, password, "Username", "Password");} 
}

protected int checkAccount(int newAccountIndicator) {
    // Logic for user login
    
    if (username == null || password == null) {
        return 1;
    }
    else {return referenceDataBase(username, password, "Username", "Password", newAccountIndicator);} 
}

private int referenceDataBase (String username, String password, String userNameKey, String passwordKey, int newAccountIndicator) {
           
    // Logic for user login
            if (username == null || password == null) {
                return 1;
            }
            else{
            Region region = Region.US_EAST_1; 
            DynamoDbClient ddb = DynamoDbClient.builder().region(region).build(); 
            return getDynamoDBItem(ddb, "Users", userNameKey, username, newAccountIndicator);}
        }




private int referenceDataBase (String username, String password, String userNameKey, String passwordKey) {
           
    // Logic for user login
            if (username == null || password == null) {
                return 1;
            }
            else{
            Region region = Region.US_EAST_1; 
            DynamoDbClient ddb = DynamoDbClient.builder().region(region).build(); 
            return getDynamoDBItem(ddb, "Users", userNameKey, username, passwordKey, password);}
        }

        


private int getDynamoDBItem(DynamoDbClient ddb, String tableName, String key, String keyVal, int newAccountIndicator) {
        //this is for login logic
        HashMap<String, AttributeValue> keyToGet = new HashMap<>();
        keyToGet.put(key, AttributeValue.builder()
                .s(keyVal)
                .build());

        GetItemRequest request = GetItemRequest.builder()
                .key(keyToGet)
                .tableName(tableName)
                .build();

        try {
            // If there is no matching item, GetItem does not return any data.
            Map<String, AttributeValue> returnedItem = ddb.getItem(request).item();
            if (returnedItem.isEmpty())
                
                return 0;
            
            
            else {
                
                return newAccountIndicator;
                }
            
            

        } catch (DynamoDbException e) {
            System.err.println(e.getMessage());
            System.exit(1);
            return 1; // Return 1 in case of an exception
        }
    }        
private int getDynamoDBItem(DynamoDbClient ddb, String tableName, String key, String keyVal, String passwordKey, String passwordVal) {
        //this is for login logic
        HashMap<String, AttributeValue> keyToGet = new HashMap<>();
        keyToGet.put(key, AttributeValue.builder()
                .s(keyVal)
                .build());

        GetItemRequest request = GetItemRequest.builder()
                .key(keyToGet)
                .tableName(tableName)
                .build();

        try {
            // If there is no matching item, GetItem does not return any data.
            Map<String, AttributeValue> returnedItem = ddb.getItem(request).item();
            if (returnedItem.isEmpty())
                
                return 1;
            
            if (!returnedItem.get(passwordKey).s().equals(passwordVal)) 
                
                return 1;
            else {
                
                return 0;
                }
            
            

        } catch (DynamoDbException e) {
            System.err.println(e.getMessage());
            System.exit(1);
            return 1; // Return 1 in case of an exception
        }
    }

private Map<String, AttributeValue> getDynamoDBItem(DynamoDbClient ddb, String tableName, String key, String keyVal, String passwordKey, String passwordVal, Map<String, AttributeValue> thing) {
        //this is for grabbing hashmaps holding lists of playlists
        HashMap<String, AttributeValue> keyToGet = new HashMap<>();
        keyToGet.put(key, AttributeValue.builder()
                .s(keyVal)
                .build());

        GetItemRequest request = GetItemRequest.builder()
                .key(keyToGet)
                .tableName(tableName)
                .build();

        try {
            // If there is no matching item, GetItem does not return any data.
            Map<String, AttributeValue> returnedItem = ddb.getItem(request).item();
            if (returnedItem.isEmpty())

                return thing;

            if (!returnedItem.get(passwordKey).s().equals(passwordVal))

                return thing;

            else {

                return returnedItem;
                }


        } catch (DynamoDbException e) {
            System.err.println(e.getMessage());
            System.exit(1);
            return thing; // Return 1 in case of an exception
        }
    }


private Map<String, AttributeValue> getDynamoDBItem(DynamoDbClient ddb, String tableName, String key, String playlistkeyval) {
        //this is for grabbing hashmaps holding either playlists or lists of playlists
        HashMap<String, AttributeValue> keyToGet = new HashMap<>();
        keyToGet.put(key, AttributeValue.builder()
                .s(playlistkeyval)
                .build());

        GetItemRequest request = GetItemRequest.builder()
                .key(keyToGet)
                .tableName(tableName)
                .build();

        return ddb.getItem(request).item();

}
}