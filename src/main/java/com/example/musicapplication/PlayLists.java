package com.example.musicapplication;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;






@Named
@SessionScoped
public class PlayLists  {
    //I need to chop up this class into multiple classes
    //This class is starting to feel spaghetti like



protected final User user;


protected Map<String, AttributeValue> userData = new HashMap<>();
protected Map<String, AttributeValue> musicData = new HashMap<>();
protected String key;
LinkedList<AttributeValue> thing;
LinkedList<String> thing2;



@Inject
public PlayLists(User user) {
    this.user = user;
    
    }
    
private void getUserMusic() {
    String userNameLoggedIn = user.getUsername();
    String userPasswordLoggedIn = user.getPassword();
    getLoggedInUserData(userNameLoggedIn, userPasswordLoggedIn);
    userData.remove("UserName");
    userData.remove("Password");        
    //this one is for grabbing the list of playlists    
}



public void getUserSongsGrouping(String playListName) throws IOException{
    //this one is for grabbing a specific playlist
    String userNameLoggedIn = user.getUsername();
    String userPasswordLoggedIn = user.getPassword();
    getLoggedInUserData(userNameLoggedIn, userPasswordLoggedIn, playListName);
    musicData.remove("UserName");
    musicData.remove("Password");
    giveMusicData();    


    //I need to review what was going on with this data retrieval value
    //That way I can properly write selectPlaylist
    
    }   
   


public String setSongKey (String key){
    this.key = key;
    return "audiopage";
}
public String giveSongKey (){
    return key;
}
public LinkedList<String> giveMusicData(){
    int indexValue = 0;
    String indexGetter;
    while (indexValue < musicData.size()){
        indexGetter = Integer.toString(indexValue);
        thing.add(musicData.get(indexGetter));
        indexValue++;
    }

    int indexUsed = 0;
    while (indexUsed < thing.size()) {
        thing2.add(thing.get(indexUsed).s());
        indexUsed++;
    } 



    return thing2;
}



    
private void getLoggedInUserData(String userNameLoggedIn, String userPasswordLoggedIn) {   
    //for grabbing the list of playlists
    DatabaseChecker ddbChecker = new DatabaseChecker(userNameLoggedIn, userPasswordLoggedIn);
    userData = ddbChecker.getMusicLists(); 
    
        }
    
private void getLoggedInUserData(String userNameLoggedIn, String userPasswordLoggedIn, String playListName) {   
    //for grabbing a specific playlist
    DatabaseChecker ddbChecker = new DatabaseChecker(userNameLoggedIn, userPasswordLoggedIn);
    musicData = ddbChecker.getMusicList(playListName); 
    
        }    




    
public void destroy(HttpSession session) {
    session.invalidate();
    }


public String getSongsGoing () {
    return "audiopage";
    //for setting a page in xhtml
}

public Set<Map.Entry<String, AttributeValue>> getUserDataEntries() throws IOException {
    getUserMusic();
    return userData.entrySet();
    //for setting a page in xhtml
}

public String setToMusicPage(){
    return "MusicPage";
    //for setting a page in xhtml
}

public String setToPlayListPage(){
    return "playlist";
    //for setting a page in xhtml
}













}
