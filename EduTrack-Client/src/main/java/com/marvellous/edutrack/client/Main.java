package com.marvellous.edutrack.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.Scanner;

/** Menu-driven Java client for the EduTrack REST API. Uses only the JDK. */
public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static String baseUrl = "http://localhost:8080/api";
    public static void main(String[] args) {
        if (args.length > 0) baseUrl = args[0].replaceAll("/$", "");
        System.out.println("EduTrack Java Client | API: " + baseUrl);
        while (true) {
            System.out.println("\n===== EduTrack Portal =====");
            System.out.println("1. Create New Batch\n2. View All Batches\n3. Update Batch Information\n4. Delete Batch\n5. Add Student to Batch\n6. View Students in a Batch\n7. View All Students\n8. Update Student\n9. Delete Student\n10. Exit");
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> createBatch(); case 2 -> request("GET", "/batches", null);
                    case 3 -> updateBatch(); case 4 -> delete("/batches", "Batch ID: ");
                    case 5 -> createStudent(); case 6 -> request("GET", "/students/batch/" + read("Batch ID: "), null);
                    case 7 -> request("GET", "/students", null); case 8 -> updateStudent();
                    case 9 -> delete("/students", "Student ID: "); case 10 -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Please choose a valid option.");
                }
            } catch (Exception ex) { System.out.println("Operation failed: " + ex.getMessage()); }
        }
    }
    private static void createBatch() throws Exception {String body="{\"name\":"+q(read("Batch name: "))+",\"fees\":"+readInt("Fees: ") +",\"schedule\":"+q(read("Schedule: "))+",\"duration\":"+q(read("Duration: "))+",\"trainer\":"+q(read("Trainer: "))+"}";request("POST","/batches",body);}
    private static void updateBatch() throws Exception {String id=read("Batch ID: ");String body="{\"name\":"+q(read("New batch name: "))+",\"fees\":"+readInt("Fees: ") +",\"schedule\":"+q(read("Schedule: "))+",\"duration\":"+q(read("Duration: "))+",\"trainer\":"+q(read("Trainer: "))+"}";request("PUT","/batches/"+id,body);}
    private static void createStudent() throws Exception {String body="{\"name\":"+q(read("Student name: "))+",\"contact\":"+q(read("Contact: "))+",\"email\":"+q(read("Email (optional, press Enter to skip): "))+",\"enrollmentDate\":"+q(read("Enrollment date (YYYY-MM-DD): "))+",\"batchId\":"+q(read("Batch ID: "))+"}";request("POST","/students",body);}
    private static void updateStudent() throws Exception {String id=read("Student ID: ");String body="{\"name\":"+q(read("Student name: "))+",\"contact\":"+q(read("Contact: "))+",\"email\":"+q(read("Email (optional): "))+",\"enrollmentDate\":"+q(read("Enrollment date (YYYY-MM-DD): "))+",\"batchId\":"+q(read("Batch ID: "))+"}";request("PUT","/students/"+id,body);}
    private static void delete(String path,String prompt) throws Exception {request("DELETE",path+"/"+read(prompt),null);}
    private static void request(String method,String path,String body) throws Exception {HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(baseUrl+path)).header("Accept","application/json");if(body==null)b.method(method,HttpRequest.BodyPublishers.noBody());else b.header("Content-Type","application/json").method(method,HttpRequest.BodyPublishers.ofString(body));HttpResponse<String> r=HTTP.send(b.build(),HttpResponse.BodyHandlers.ofString());System.out.println("HTTP "+r.statusCode());System.out.println(r.body().isBlank()?"Operation completed successfully.":r.body());}
    private static String read(String prompt){System.out.print(prompt);return IN.nextLine().trim();}
    private static int readInt(String prompt){while(true){try{return Integer.parseInt(read(prompt));}catch(NumberFormatException ex){System.out.println("Enter a valid whole number.");}}}
    private static String q(String value){if(value.isEmpty())return "null";return "\""+value.replace("\\","\\\\").replace("\"","\\\"")+"\"";}
}
