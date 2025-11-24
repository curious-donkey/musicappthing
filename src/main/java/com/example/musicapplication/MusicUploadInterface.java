package com.example.musicapplication;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.Conversation;
import jakarta.enterprise.context.ConversationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.transfer.s3.S3TransferManager;

@Named
@ConversationScoped
public class MusicUploadInterface{

private final User user;
private final String userName;
private final String password;
private final Conversation conversation;
private Map<String, AttributeValue> userData = new HashMap<>();
private Map<String, AttributeValue> musicData = new HashMap<>();
@SuppressWarnings("FieldMayBeFinal")
private Map<String, AttributeValue> musicData2 = new HashMap<>();    
@SuppressWarnings("FieldMayBeFinal")
private LinkedList<AttributeValue> thing = new LinkedList<>();
@SuppressWarnings("FieldMayBeFinal")
private LinkedList<String> thing2 = new LinkedList<>();
@SuppressWarnings("FieldMayBeFinal")
private LinkedList <String> songList = new LinkedList<>();
@SuppressWarnings("FieldMayBeFinal")
private LinkedList <String> playlistList = new LinkedList<>();
private Map<String, AttributeValue> userData2 = new HashMap<>();

@Inject
public MusicUploadInterface(User user, Conversation conversation) {
    this.user = user;
    this.userName = user.getUsername();
    this.password = user.getPassword();
    this.conversation = conversation;
} 



public String getReturnLink () {
    conversation.end();
    return "MusicPage";
}

public List <String> showCurrentPlaylistList(){
    //userData one represents the data for a user
    //this one is for grabbing the list of playlists
    String userNameLoggedIn = user.getUsername();
    String userPasswordLoggedIn = user.getPassword();
    getLoggedInUserData(userNameLoggedIn, userPasswordLoggedIn);
    userData2.putAll(userData);
    userData.remove("UserName");
    userData.remove("Password");
    LinkedList<String> thing3 = new LinkedList<>();
    thing3.addAll(userData.keySet());
    //this is for displaying the list of playlists so the user can select which one they want to edit
    return thing3;
}

public List <String> showCurrentSongList(String playListName){
    //musicData represents an individual playlist
    //this one is for grabbing a specific playlist
    String userNameLoggedIn = user.getUsername();
    String userPasswordLoggedIn = user.getPassword();
    getLoggedInUserData(userNameLoggedIn, userPasswordLoggedIn, playListName);
    musicData2.putAll(musicData);
    musicData.remove("playlistName");
    musicData.remove("UserName");
    musicData.remove("Password");
       

    //musicData2 will be what actually interacts with the database when doing write actions
    //musicData is for read actions
    //I need to review what was going on with this data retrieval value
    //That way I can properly write selectPlaylist
    

    //this is for displaying the specific playlist
    return giveMusicData();
}



public String selectUploadSongInterface () {
    conversation.begin();
    return "UploadSong";
}

public String makeNewBlankPlayList(String playlistName){
    System.out.println("making new playlist");
    HashMap<String, AttributeValue> newPlayList = new HashMap<>();
    HashMap<String, AttributeValue> playListScaffolding = new HashMap<>();
    newPlayList.put(playlistName, AttributeValue.builder().m(playListScaffolding).build());
    
    HashMapChecker hmc = new HashMapChecker(newPlayList, userData);
    if ("PlaylistName already exists".equals(hmc.checkForPlaylistSharingName())) {
        return("PlaylistName already exists");
    }
    else{
        newPlayList.put("playlistName", AttributeValue.builder().s(playlistName).build());
        newPlayList.put("UserName", AttributeValue.builder().s(userName).build());
        newPlayList.put("Password", AttributeValue.builder().s(password).build());
        makeDynamoDBRecord(newPlayList, playlistName);
        //remember that a new playlist needs a key to identify it by, so it cant be all index values as the key
        return "Playlist created Successfully";
    }
    
    
}

public void addSongToEndOfPlaylist(){
    System.out.println("adding song to playlist");
    
}

public void addSongToBeginningOfPlaylist(String songNameString, String playlistName){
    
    if (musicData2.get("1") == null){
        musicData2.put("1", AttributeValue.builder().s(songNameString).build());
    }
    else{
        //
        HashMap<String, AttributeValue> musicData3 = new HashMap<>();
        int indexMaxValue = musicData2.size();
        int startingCounterValue = 4;
        while (startingCounterValue <= indexMaxValue){
            if (startingCounterValue == 4){
                musicData3.put(Integer.toString(startingCounterValue - 3), AttributeValue.builder().s(songNameString).build());
                AttributeValue songName = musicData2.get(Integer.toString(startingCounterValue));
                musicData3.put(Integer.toString(startingCounterValue - 2), songName);
                startingCounterValue = startingCounterValue + 2;  
            }
            else{
            AttributeValue songName = musicData2.get(Integer.toString(startingCounterValue));
            musicData3.put(Integer.toString(startingCounterValue - 3), songName);
            musicData2.remove(Integer.toString(startingCounterValue));
            startingCounterValue++;}
        }
        musicData2.putAll(musicData3);
    
    userData2.put(playlistName, AttributeValue.builder().m(musicData2).build());
        //I still need to write the part to move a file to s3 if needed
    DynamoDbClient ddb = DynamoDbClient.builder()
            .region(Region.US_EAST_1)
            .build();
    DatabaseInserter ddbInserter = new DatabaseInserter(userName, password);

    //write s3 checker to check if the song is already uploaded
        //also need to write the part to move a file to s3 if needed
    ddbInserter.updateTableItem(ddb, "users", userName, userData, userName, userData2.get(playlistName));
        

    }
    System.out.println("adding song to playlist");
}


public void addSongToEndOfPlaylist(String songName, String playlistName, URI filePathUri){
    int indexMaxValue = musicData2.size() + 1;
    String indexStringString = Integer.toString(indexMaxValue);
    musicData2.put(indexStringString, AttributeValue.builder().s(songName).build());
    userData2.put(playlistName, AttributeValue.builder().m(musicData2).build());
    DynamoDbClient ddb = DynamoDbClient.builder()
            .region(Region.US_EAST_1)
            .build();

    DatabaseInserter databaseInserter = new DatabaseInserter(userName, password);
    databaseInserter.updateTableItem(ddb, "users", userName, userData2, userName, userData2.get(playlistName));
    S3TransferManager s3TransferManager = S3TransferManager.create();
    S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();
    S3Interactor s3Interactor = new S3Interactor(s3TransferManager, s3Client, "nathanielnarofsky", "s3://nathanielnarofsky/testFolder/MusicApplication/username/" + userName + "/", filePathUri);
    s3Interactor.uploadItem();
    //this will be a method for uploading files
    //I will tell users that they should include artist name in songname if they want to upload same-named songs that are from different artists
    
}


public void addSongToBeginningOfPlaylist(URI filePathOfInsertedFile, String songNameString, String playlistName){
    System.out.println("adding song to playlist");
    //I just need to do the s3 methods for this page and then do the "page switchers"
    //and then finally complete the xhtml sheets
    //I may want to add storage for Song metadata at some point, but right now that would be scope creep
    addSongToBeginningOfPlaylist(songNameString, playlistName);
    S3TransferManager s3TransferManager = S3TransferManager.create();
    S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();
    S3Interactor s3Interactor = new S3Interactor(s3TransferManager, s3Client, "nathanielnarofsky", "s3://nathanielnarofsky/testFolder/MusicApplication/username/" + userName + "/", filePathOfInsertedFile);
    s3Interactor.uploadItem();


}

public void insertSongIntoPlaylist(int indexValue, String playlistName, String songNameString){
    //for inserting an already uploaded song to another playlist
    System.out.println("inserting song into playlist");
    //slice it into three hashmaps
    //one is the identifying keys
    //the second is the songs before the index value
    //and the third is the songs after the index value
    //then I will recombine them and put it in userData2 where it will be the same method as above method
    if (musicData2.get(Integer.toString(indexValue)) == null){
        musicData2.put(Integer.toString(indexValue), AttributeValue.builder().s(songNameString).build());
    }
    else{
        HashMap<String, AttributeValue> musicData3 = new HashMap<>();
        HashMap<String, AttributeValue> musicData4 = new HashMap<>();
        musicData3.put("playlistName", AttributeValue.builder().s(playlistName).build());
        musicData3.put("UserName", AttributeValue.builder().s(userName).build());
        musicData3.put("Password", AttributeValue.builder().s(password).build());
        
        musicData2.remove("playlistName");
        musicData2.remove("UserName");
        musicData2.remove("Password");

        int indexMaxValue = musicData3.size();
        int startingCounterValue = 1;
        if (indexValue == indexMaxValue) {
            musicData4.put(Integer.toString(indexValue + 1), musicData2.get(Integer.toString(indexValue)));
            musicData3.putAll(musicData2);
            musicData3.put(Integer.toString(indexValue), AttributeValue.builder().s(songNameString).build());
            musicData3.putAll(musicData4);
        }
        if (indexValue == 1) {
            addSongToBeginningOfPlaylist(songNameString, playlistName);            
        }
        if (indexValue > startingCounterValue && indexValue < indexMaxValue){
            while (startingCounterValue < indexValue){
                musicData3.put(Integer.toString(startingCounterValue), musicData2.get(Integer.toString(startingCounterValue)));
                musicData2.remove(Integer.toString(startingCounterValue));
                startingCounterValue++;
            }
            while (startingCounterValue == indexValue){
                musicData3.put(Integer.toString(startingCounterValue), AttributeValue.builder().s(songNameString).build());
                startingCounterValue++;
            }
            while (startingCounterValue <= indexMaxValue){
                musicData3.put(Integer.toString(startingCounterValue), musicData2.get(Integer.toString(startingCounterValue - 1)));
                musicData2.remove(Integer.toString(startingCounterValue - 1));
                startingCounterValue++;
            }  
        }
        else{
            System.out.println("index value is out of bounds");
        }
        musicData2.putAll(musicData3);
    }
    DynamoDbClient ddb = DynamoDbClient.builder()
            .region(Region.US_EAST_1)
            .build();

    DatabaseInserter databaseInserter = new DatabaseInserter(userName, password);
    databaseInserter.updateTableItem(ddb, "users", userName, userData2, userName, userData2.get(playlistName));

}

public void insertSongIntoPlaylist(int indexValue, String playlistName, String songNameString , URI filePathOfInsertedFile){
    //for inserting a song from local storage
    //so basically a carbon-copy of its overload twin
    if (musicData2.get(Integer.toString(indexValue)) == null){
        musicData2.put(Integer.toString(indexValue), AttributeValue.builder().s(songNameString).build());
    }
    else{
        HashMap<String, AttributeValue> musicData3 = new HashMap<>();
        HashMap<String, AttributeValue> musicData4 = new HashMap<>();
        musicData3.put("playlistName", AttributeValue.builder().s(playlistName).build());
        musicData3.put("UserName", AttributeValue.builder().s(userName).build());
        musicData3.put("Password", AttributeValue.builder().s(password).build());
        
        musicData2.remove("playlistName");
        musicData2.remove("UserName");
        musicData2.remove("Password");

        int indexMaxValue = musicData3.size();
        int startingCounterValue = 1;
        if (indexValue == indexMaxValue) {
            musicData4.put(Integer.toString(indexValue + 1), musicData2.get(Integer.toString(indexValue)));
            musicData3.putAll(musicData2);
            musicData3.put(Integer.toString(indexValue), AttributeValue.builder().s(songNameString).build());
            musicData3.putAll(musicData4);
        }
        if (indexValue == 1) {
            addSongToBeginningOfPlaylist(songNameString, playlistName);            
        }
        if (indexValue > startingCounterValue && indexValue < indexMaxValue){
            while (startingCounterValue < indexValue){
                musicData3.put(Integer.toString(startingCounterValue), musicData2.get(Integer.toString(startingCounterValue)));
                musicData2.remove(Integer.toString(startingCounterValue));
                startingCounterValue++;
            }
            while (startingCounterValue == indexValue){
                musicData3.put(Integer.toString(startingCounterValue), AttributeValue.builder().s(songNameString).build());
                startingCounterValue++;
            }
            while (startingCounterValue <= indexMaxValue){
                musicData3.put(Integer.toString(startingCounterValue), musicData2.get(Integer.toString(startingCounterValue - 1)));
                musicData2.remove(Integer.toString(startingCounterValue - 1));
                startingCounterValue++;
            }  
        }
        else{
            System.out.println("index value is out of bounds");
        }
        musicData2.putAll(musicData3);
        userData2.put(playlistName, AttributeValue.builder().m(musicData2).build());
    }
    DynamoDbClient ddb = DynamoDbClient.builder()
            .region(Region.US_EAST_1)
            .build();

    DatabaseInserter databaseInserter = new DatabaseInserter(userName, password);
    databaseInserter.updateTableItem(ddb, "users", userName, userData2, userName, userData2.get(playlistName));
    //write s3 stuff here
    S3TransferManager s3TransferManager = S3TransferManager.create();
    S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();
    S3Interactor s3Interactor = new S3Interactor(s3TransferManager, s3Client, "nathanielnarofsky", "s3://nathanielnarofsky/testFolder/MusicApplication/username/" + userName + "/", filePathOfInsertedFile);
    s3Interactor.uploadItem();
}
public void removeSongFromPlaylist(int indexValue, String playlistName){
    System.out.println("removing song from playlist");
    //I will slice in three like prior but I will be decrementing rather than incrementing

    musicData2.remove(Integer.toString(indexValue));
    HashMap<String, AttributeValue> musicData3 = new HashMap<>();
    musicData3.put("playlistName", AttributeValue.builder().s(playlistName).build());
    musicData3.put("UserName", AttributeValue.builder().s(userName).build());
    musicData3.put("Password", AttributeValue.builder().s(password).build());
    musicData2.remove("playlistName");
    musicData2.remove("UserName");
    musicData2.remove("Password");
    int indexMaxValue = musicData2.size();
    int indexMinValue = 0;
    int startingCounterValue = 1;
    if (indexMaxValue == indexMinValue){
        userData2.remove(playlistName);
    }
    if (indexValue == indexMaxValue){
        musicData3.putAll(musicData2);
        userData2.put(playlistName, AttributeValue.builder().m(musicData3).build());
    }
    if (indexValue == indexMinValue){
        while (indexValue < indexMaxValue){
            musicData3.put(Integer.toString(indexValue), musicData2.get(Integer.toString(indexValue + 1)));
            indexValue++;
        }
        userData2.put(playlistName, AttributeValue.builder().m(musicData3).build());
    }
    else{
        while (startingCounterValue < indexValue){
            musicData3.put(Integer.toString(startingCounterValue), musicData2.get(Integer.toString(startingCounterValue)));
            startingCounterValue++;
        }
        startingCounterValue++;
        while (startingCounterValue <= indexMaxValue){
            musicData3.put(Integer.toString(startingCounterValue - 1), musicData2.get(Integer.toString(startingCounterValue)));
            startingCounterValue++;
        }
        userData2.put(playlistName, AttributeValue.builder().m(musicData3).build());
    }

    
    DynamoDbClient ddb = DynamoDbClient.create();
    DatabaseInserter databaseInserter = new DatabaseInserter(userName, password);
    databaseInserter.updateTableItem(ddb, "users", userName, userData2, playlistName, userData2.get(playlistName));
    //write a method for checking if an item is still present in at least one playlist
    if (checkIfSongIsStillInLibrary(musicData3.get(Integer.toString(indexValue)).s()).equals("does not exist in library"))
    {
        S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();
        ArrayList<ObjectIdentifier> keys = new ArrayList<>();
        keys.add(ObjectIdentifier.builder().key(musicData3.get(Integer.toString(indexValue)).s()).build());
        S3Interactor s3Interactor = new S3Interactor(s3Client, "nathanielnarofsky", keys);
        s3Interactor.deleteBucketObject();
    } 
    
}

public String checkIfSongIsStillInLibrary(String songName){




    HashMap<String, AttributeValue> musicData5 = new HashMap<>();
    HashMap<String, AttributeValue> userData3 = new HashMap<>();
    userData3.putAll(userData2);
    userData3.remove("UserName");
    userData3.remove("Password");
    userData3.remove("email");
    for (String key : userData3.keySet()) {
        musicData5.putAll(userData3.get(key).m());
            for (int i = 1; i <= musicData5.size(); i++) {
                if (musicData5.get(Integer.toString(i)).s().equals(songName)) {
                    return "exists";
                }
            }
    }



    return "does not exist in library";
}







public void removeSongFromLibrary(String songNameString){
    System.out.println("removing song from library");
    //like above but I will need to check other playlists under the user
    //and I will need to remove the song from their s3 folder
    HashMap<String, AttributeValue> userData4 = new HashMap<>();
    userData4.putAll(userData2);
    userData4.remove("UserName");
    userData4.remove("Password");
    for (String key : userData4.keySet()) {
        HashMap<String, AttributeValue> musicData5 = new HashMap<>();
        musicData5.putAll(userData4.get(key).m());
            for (int i = 1; i <= musicData5.size(); i++) {
                if (musicData5.get(Integer.toString(i)).s().equals(songNameString)) {
                    removeSongFromPlaylist(i, key);
                }
            }
    }
    //a stream might be able to be used here to improve performance/maintainability
    //invoke s3 method here for removing from s3 folder
    S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();
    ArrayList<ObjectIdentifier> keys = new ArrayList<>();
    keys.add(ObjectIdentifier.builder().key(songNameString).build());
    S3Interactor s3Interactor = new S3Interactor(s3Client, "nathanielnarofsky", keys);
    s3Interactor.deleteBucketObject();

}



public void makeNewPlaylistByUpload() {
    System.out.println("uploading playlist");
    //this will involve uploading a whole folder of songs
    //then I will make a new playlist referencing it in dynamodb

    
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




public List<String> giveMusicData(){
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











private void makeDynamoDBRecord (Map<String, AttributeValue> playListToAddToUserData, String mapNameString) {
    //this one is for handling situations where objects are already in s3
    //this method will utilized musicData2 as it is for putting stuff in the database
    //this method will specify the playlist to put the song in
    //this method will also be used to create a new playlist
    DatabaseInserter ddbInserter = new DatabaseInserter(userName, password);
    Region region = Region.US_EAST_1;
    DynamoDbClient ddb = DynamoDbClient.builder().region(region).build();
    if (playListToAddToUserData.size() == 3){
        //I need to make sure to package the playlist into the "master hashmap" so I can run an "update" operation
        userData2.put(mapNameString, AttributeValue.builder().m(playListToAddToUserData).build());
        ddbInserter.updateTableItem(ddb, "users", mapNameString, userData2, mapNameString, userData2.get(mapNameString));
    }
    if (playListToAddToUserData.size() > 3){
        //same for this mode
        //I need to make sure to package the playlist into the "master hashmap" so I can run an "update" operation
        userData2.put(mapNameString, AttributeValue.builder().m(playListToAddToUserData).build());
        ddbInserter.updateTableItem(ddb, "users", mapNameString, userData2, mapNameString, userData2.get(mapNameString));
    }
    else{
        //something is wrong if size is less than three and this method is activated
        System.out.println("something went wrong");
    }
}










private String putObjectInS3 (){
    System.out.println("putting object in s3");
    String key = "test";
    DatabaseChecker ddbChecker = new DatabaseChecker(userName, password);
    DatabaseInserter ddbInserter = new DatabaseInserter(userName, password);
    





    return key;


}
}
