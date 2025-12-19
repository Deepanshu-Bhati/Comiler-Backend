    package backend.example.backend.Services;

    import java.io.BufferedReader;
    import java.io.InputStream;
    import java.io.InputStreamReader;
    import java.io.OutputStream;
    import java.net.URI;
    // import com.fasterxml.jackson.databind.JsonNode;
// import com.fasterxml.jackson.databind.ObjectMapper;


    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Component;
    import org.springframework.web.socket.CloseStatus;
    import org.springframework.web.socket.TextMessage;
    import org.springframework.web.socket.WebSocketSession;
    import org.springframework.web.socket.handler.TextWebSocketHandler;
    import org.springframework.web.util.UriComponentsBuilder;

    import backend.example.backend.Entity.ProcessStore;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
    @Component
    public class Websocket extends TextWebSocketHandler {
// tools.jackson.databind.ObjectMapper
        private static final ObjectMapper mapper = new ObjectMapper();
        

        
        @Autowired
        ProcessStore processStore;

        
        
        @Override 
        public void afterConnectionEstablished(WebSocketSession session) throws Exception{



            URI uri=session.getUri();
            if(uri ==null){
                
                session.sendMessage(new TextMessage("you have not enter the id "));
                session.close();    
                return;
            }

            String id=UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("id");
            if(id ==null){
                session.sendMessage(new TextMessage("the id is not correct "));
                session.close();
                return;
            }
            session.getAttributes().put("id",id);

            Process process=processStore.get(id);

            if(process == null){
                session.sendMessage(new TextMessage("Invalid session id"));
                session.close();
                return;
            }
            stream(process.getInputStream(), session);
            stream(process.getErrorStream(), session);

            
        }

        public void stream(InputStream input ,WebSocketSession session){
            new Thread(()->{
                try(BufferedReader br=new BufferedReader(new InputStreamReader(input    ))) {
                    String line;
                    while((line=br.readLine())!=null &&session.isOpen()){
                    session.sendMessage(new TextMessage(line));
                    }
                }catch(Exception e){
                    e.printStackTrace();
                }
            }).start();
        }
        @Override
        public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        
            String payload = message.getPayload();
        
            JsonNode node;
            try {
                node = mapper.readTree(payload);
            } catch (Exception e) {
                session.sendMessage(new TextMessage("Invalid payload format"));
                return;
            }
        
            String type = node.get("type").asString();
            JsonNode valueNode = node.get("value");
        
            OutputStream os = processStore.get((String)session.getAttributes().get("id")).getOutputStream();
        
            if ("number".equals(type)) {
        
                int num = valueNode.asInt();
        
                os.write((num + "\n").getBytes()); 
                os.flush();
        
            } else if ("string".equals(type)) {
        
                String text = valueNode.asString();
        
                os.write((text + "\n").getBytes());
                os.flush();
        
            } else {
                session.sendMessage(new TextMessage("Unknown type: " + type));
            }
        }
        

                @Override
        public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
            String id = (String) session.getAttributes().get("id");
            
            Process process = processStore.get(id);
            processStore.remove(id);
            if (process != null) {
                process.destroy();
            }
        }



    }
