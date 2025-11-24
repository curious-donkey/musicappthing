package com.example.musicapplication;

import java.util.HashMap;
import java.util.Map;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class HashMapChecker {

private Map<String, AttributeValue> heldHashMap = new HashMap<>();
private Map<String, AttributeValue> containerHashMap = new HashMap<>();


    public HashMapChecker(Map<String, AttributeValue> heldHashMap, Map<String, AttributeValue> containerHashMap){
        this.heldHashMap = heldHashMap;
        this.containerHashMap = containerHashMap;
    }

protected String checkForPlaylistSharingName(){
        if (containerHashMap.get((heldHashMap.get("PlaylistName")).toString()).s().equals(heldHashMap.get("PlaylistName").toString())){
            return "PlaylistName already exists";
        }
        else {
            return "PlaylistName";
        } 
}



}
