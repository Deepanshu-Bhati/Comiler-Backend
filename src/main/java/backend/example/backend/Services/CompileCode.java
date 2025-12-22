package backend.example.backend.Services;

// import java.io.BufferedReader;
// import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import backend.example.backend.Entity.CodeRequest;
import backend.example.backend.Entity.ProcessStore;

@Service
public class CompileCode {
    
    
    @Autowired
    private FileService fileService;
    @Autowired
    private ProcessStore processStore;



    public ResponseEntity<String> execute_Code(CodeRequest code){
        try{
            
            Path file =fileService.createFile(code);
            Path dir=file.getParent();
            String language=code.getLanguage().toLowerCase();
            
            ProcessBuilder pb;
            if(language.equals("java")){
                pb=new ProcessBuilder(
                    "/usr/bin/docker","run","--rm","-i",
                    "-v",dir.toAbsolutePath()+":/app",
                    "-w","/app",
                    "eclipse-temurin:17",
                    "bash","-c",
                    "javac Main.java && java Main"
                );
            } else if(language.equals("cpp")){
                pb=new ProcessBuilder(
                    "docker","run","--rm",
                    "-v",dir.toAbsolutePath()+":/app",
                    "-w" ,"/app",
                    "gcc:latest",
                    "bash","-c",
                    "g++ Main.cpp -o Main && ./Main"
                );
            }else{
            return ResponseEntity.badRequest().body("the language is not supported");
        }
        pb.redirectErrorStream(true);
        Process process=pb.start();
        String id=UUID.randomUUID().toString() ;
        processStore.put(id, process);
        return ResponseEntity.ok().body(id);
    }catch (Exception e){
        return ResponseEntity.badRequest().body("Technical issue"+e);
    }
}
}
