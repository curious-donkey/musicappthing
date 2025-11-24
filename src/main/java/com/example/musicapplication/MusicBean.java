package com.example.musicapplication;
import java.io.InputStream;
import java.net.URI;
import java.util.LinkedList;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.transfer.s3.S3TransferManager;

@Named
@SessionScoped
public class MusicBean {
//This one is for the actual interaction with the music

private PlayLists playLists;
private DatabaseChecker databaseChecker;

@Inject
public MusicBean(PlayLists playLists){
    this.playLists = playLists;
    this.databaseChecker = new DatabaseChecker(playLists.user.getUsername(), playLists.user.getPassword());
    this.playLists.user.defaultFilePathURI = databaseChecker.getDefaultFilePathURI(playLists.user.getUsername());
}



@SuppressWarnings("FieldMayBeFinal")
private String keyItem = playLists.giveSongKey();
private final LinkedList<String> thing2 = playLists.giveMusicData();

private URI filePathString = databaseChecker.getDefaultFilePathURI(playLists.user.getUsername());

public void setFilePathString (URI filePathString){
    this.filePathString = filePathString;
}




@SuppressWarnings("FieldMayBeFinal")
private int indexValue = Integer.parseInt(keyItem);


public InputStream produceSongFromMusicData (){

String actualItem = thing2.get(indexValue);    
try(
S3TransferManager s3TransferManager = S3TransferManager.create();
S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();)

{S3Interactor s3Interactor = new S3Interactor(s3TransferManager, s3Client, "nathanielnarofsky/testFolder/MusicApplication/username", actualItem);

//write a method to construct a session scoped bean
//that bean will be used for the music streaming
return s3Interactor.streamMusicFile(s3Interactor.provideBucketName(), s3Interactor.provideKey());
//for streaming the song
}}

public InputStream nextSong (){
    String actualItem = thing2.get(indexValue); 
    
    if (indexValue == thing2.size()-1){
        return produceSongFromMusicData();
    } else {
        try(
        S3TransferManager s3TransferManager = S3TransferManager.create();
        S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();){

        S3Interactor s3Interactor = new S3Interactor(s3TransferManager, s3Client, "nathanielnarofsky/testFolder/MusicApplication/username", actualItem);
        indexValue++;
        return s3Interactor.streamMusicFile(s3Interactor.provideBucketName(), s3Interactor.provideKey());
        }}
    //for streaming the next song in the playlist
}

public InputStream previousSong (){

String actualItem = thing2.get(indexValue - 1); 

    
    if (indexValue < 1) {
        return produceSongFromMusicData();
    } else {
        try(
        S3TransferManager s3TransferManager = S3TransferManager.create();
        S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build())
        {S3Interactor s3Interactor = new S3Interactor(s3TransferManager, s3Client, "nathanielnarofsky/testFolder/MusicApplication/username", actualItem);
        indexValue--;
        return s3Interactor.streamMusicFile(s3Interactor.provideBucketName(), s3Interactor.provideKey());
    //for streaming the previous song in the playlist
    }}

}

public void downloadTheSong (){
//
String actualItem = thing2.get(indexValue);
S3TransferManager transferManager = S3TransferManager.create();
S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();
S3Interactor s3Interactor = new S3Interactor(transferManager, s3Client, "nathanielnarofsky/testFolder/MusicApplication/username", actualItem, filePathString);
s3Interactor.downloadFile(transferManager, s3Interactor.provideBucketName(), s3Interactor.provideKey(), s3Interactor.provideDownloadedFileWithPath());
}


public void addSongToAnotherPlaylist(){
    //this one has yet to be made
}


public String backToPlayList (){
    return "SongScene";
}

public String backToListSelection (){
    return "playlist";
}








}