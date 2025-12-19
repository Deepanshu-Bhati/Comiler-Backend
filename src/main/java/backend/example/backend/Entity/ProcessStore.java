package backend.example.backend.Entity;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class ProcessStore {
    private final ConcurrentHashMap<String ,Process> processMap=new ConcurrentHashMap<>();


    public void put(String id,Process process){
        processMap.put(id, process);
    }

    public Process get(String id){
        return processMap.get(id);
    }
    public Process remove(String id){
        return processMap.remove(id);
    }
    public boolean contains(String id){
        return processMap.containsKey(id);
    }
}
