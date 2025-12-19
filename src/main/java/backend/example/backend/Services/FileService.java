package backend.example.backend.Services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.springframework.stereotype.Service;

// import org.apache.tomcat.util.http.fileupload.impl.IOFileUploadException;

import backend.example.backend.Entity.CodeRequest;
@Service
public class FileService {
    public  Path  createFile(CodeRequest code)throws IOException {
        Path tempdir=Files.createTempDirectory("code-");
        Path file=tempdir.resolve("Main."+code.getLanguage().toLowerCase());
        Files.write(file, code.getCode().getBytes(), StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);
        return file;
    }
}
