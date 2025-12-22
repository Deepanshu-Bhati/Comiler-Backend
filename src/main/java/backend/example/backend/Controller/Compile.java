package backend.example.backend.Controller;
import org.springframework.web.bind.annotation.RestController;
import backend.example.backend.Entity.CodeRequest;
import backend.example.backend.Services.CompileCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;



@CrossOrigin(
    origins = "http://localhost:3000",
    allowedHeaders = "*",
    methods = {RequestMethod.GET,RequestMethod.POST}

)


@RestController
public class Compile {
    @Autowired
    private CompileCode compileCode;


    @GetMapping("/ping")
    public String ping() {
        return "alive";
    }

    
    @PostMapping("/compile")
    public ResponseEntity<String> postMethodName(@RequestBody CodeRequest entity) {
        System.out.println(entity);
        ResponseEntity<String> output= compileCode.execute_Code(entity);
        return output;
    }
    
}
