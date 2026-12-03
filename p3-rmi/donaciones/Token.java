
import java.io.Serializable;

public class Token implements Serializable {
   
    private static final long serialVersionUID = 1L;

    public String lastHolder; //ultimo en poseer el token

    public Token() {}

    public Token(String lastHolder) {
        this.lastHolder = lastHolder;
    }
} 
    

