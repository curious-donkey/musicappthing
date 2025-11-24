package com.example.musicapplication;

import java.net.URI;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.transfer.s3.S3TransferManager;


@Named
@RequestScoped
public class Registration {

private String userName;
private String email;
private String password;
private String confirmPassword;
private URI defaultFilePath;




public void setUsername(String userName) {
    this.userName = userName;
}

public void setEmail(String email) {
    this.email = email;
}
public void setPassword(String password) {
    this.password = password;
}
public void setConfirmPassword(String confirmPassword) {
    this.confirmPassword = confirmPassword;
}
public void setDefaultFilePath(URI defaultFilePath) {
    this.defaultFilePath = defaultFilePath;
}

public String confirmRegistration () {
    DatabaseChecker databaseChecker = new DatabaseChecker(userName, password);
    if (databaseChecker.checkAccount() == 0) {
        return "musthavepassword";
    } 
    if (!password.equals(confirmPassword)) {
        return "passworddidntmatch";
    } 
    if (password.length() < 8) {
        return "passwordtooshort";
    }
    if (databaseChecker.checkAccount() == 2){
        return "namealreadyexits";
    }
    else {
        DatabaseInserter databaseInserter = new DatabaseInserter(userName, password, email, defaultFilePath);
        databaseInserter.writeNewUserToDatabase();
        S3TransferManager s3TransferManager = S3TransferManager.create();
        S3Client s3Client = S3Client.builder().region(Region.US_EAST_1).build();
        S3Interactor s3Interactor = new S3Interactor(s3TransferManager, s3Client, "nathanielnarofsky", "s3://nathanielnarofsky/testFolder/MusicApplication/username/" + userName);
        s3Interactor.createFolder();
        return "success";
    }
    
}

}
