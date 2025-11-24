package com.example.musicapplication;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Paths;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.transfer.s3.S3TransferManager;
import software.amazon.awssdk.transfer.s3.model.CompletedDirectoryUpload;
import software.amazon.awssdk.transfer.s3.model.CompletedFileDownload;
import software.amazon.awssdk.transfer.s3.model.CompletedFileUpload;
import software.amazon.awssdk.transfer.s3.model.DirectoryUpload;
import software.amazon.awssdk.transfer.s3.model.DownloadFileRequest;
import software.amazon.awssdk.transfer.s3.model.FileDownload;
import software.amazon.awssdk.transfer.s3.model.FileUpload;
import software.amazon.awssdk.transfer.s3.model.UploadDirectoryRequest;
import software.amazon.awssdk.transfer.s3.model.UploadFileRequest;



public class S3Interactor {
    private final String bucketName;
    private String key;
    private String downloadedFileWithPath;
    private URI filePathURI;
    private S3TransferManager transferManager;
    private final S3Client s3Client;
    private static final Logger logger = LoggerFactory.getLogger(S3Interactor.class);
    private List<ObjectIdentifier> keys;


    //use dynamodb to store file types and where files go on a system
    //I will just write methods that concatenate the strings into useful file paths and such
    // The plan is to use strictly these methods already made
    // Design constructors to use those methods
    // The constructors will be for instantiating the variables
    // Focus on better design for the methods that input into the constructors

    public S3Interactor (S3TransferManager transferManager, S3Client s3Client, String bucketName, String key, URI filePathURI) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.transferManager = transferManager;
        this.key = key;
        this.filePathURI = filePathURI;
    }
    public S3Interactor (S3TransferManager transferManager, S3Client s3Client, String bucketName, String key, String downloadedFileWithPath) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.transferManager = transferManager;
        this.key = key;
        this.downloadedFileWithPath = downloadedFileWithPath;
    }
    public S3Interactor (S3TransferManager transferManager, S3Client s3Client, String bucketName, String key) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.transferManager = transferManager;
        this.key = key;
        //this one is for grabbing songs
        //also for creating user folders
    }
    public S3Interactor (S3Client s3Client, String bucketName, List<ObjectIdentifier> keys) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.keys = keys;
        //this one is for grabbing songs
        //also for creating user folders
    }




public String provideBucketName () {
    return this.bucketName;
}
public String provideKey () {
    return this.key;
}
public String provideDownloadedFileWithPath () {
    return this.downloadedFileWithPath;
}
public URI provideFilePathURI () {
    return this.filePathURI;
}
public S3TransferManager provideTransferManager () {
    return this.transferManager;
}
public S3Client provideS3Client () {
    return this.s3Client;
}







public InputStream streamMusicFile() {
    GetObjectRequest getObjectRequest = GetObjectRequest.builder()
        .bucket(bucketName)
        .key(key)
        .build();
    
    return s3Client.getObject(getObjectRequest);
    // This is an InputStream you can stream directly
    // This will be for putting audio on the page for listening by "users"
    //html can use this method to serve video too
}

public void createFolder(){
    PutObjectRequest putObjectRequest = PutObjectRequest.builder()
        .bucket(bucketName)
        .key(key.endsWith("/") ? key : key + "/")
        .build();
    
    s3Client.putObject(putObjectRequest, RequestBody.empty());
}





    
public String uploadItem() {
        UploadFileRequest uploadFileRequest = UploadFileRequest.builder()
            .putObjectRequest(b -> b.bucket(bucketName).key(key))
            .source(Paths.get(filePathURI))
            .build();

        FileUpload fileUpload = transferManager.uploadFile(uploadFileRequest);

        CompletedFileUpload uploadResult = fileUpload.completionFuture().join();
        return uploadResult.response().eTag();
        // For putting stuff in the bucket
    }


public Integer uploadDirectory() {
        DirectoryUpload directoryUpload = transferManager.uploadDirectory(UploadDirectoryRequest.builder()
                .source(Paths.get(filePathURI))
                .bucket(bucketName)
                .build());

        CompletedDirectoryUpload completedDirectoryUpload = directoryUpload.completionFuture().join();
        completedDirectoryUpload.failedTransfers()
                .forEach(fail -> logger.warn("Object [{}] failed to transfer", fail));
        return completedDirectoryUpload.failedTransfers().size();
    }

public void deleteBucketObject() {
        // Delete multiple objects in one request.
        Delete del = Delete.builder()
            .objects(keys)
            .build();

        try {
            DeleteObjectsRequest multiObjectDeleteRequest = DeleteObjectsRequest.builder()
                .bucket(bucketName)
                .delete(del)
                .build();

            s3Client.deleteObjects(multiObjectDeleteRequest);
            System.out.println("Multiple objects are deleted!");

        } catch (S3Exception e) {
            System.err.println(e.awsErrorDetails().errorMessage());
            System.exit(1);
        }
    }




public Long downloadFile() {
        DownloadFileRequest downloadFileRequest = DownloadFileRequest.builder()
                .getObjectRequest(b -> b.bucket(bucketName).key(key))
                .destination(Paths.get(downloadedFileWithPath))
                .build();
        // I am interpreting this as meaning "set the file name/path for the file downloaded"
        FileDownload downloadFile = transferManager.downloadFile(downloadFileRequest);

        CompletedFileDownload downloadResult = downloadFile.completionFuture().join();
        
        logger.info("Content length [{}]", downloadResult.response().contentLength());
        return downloadResult.response().contentLength();
        // this is for grabbing stuff from the bucket
    }




}