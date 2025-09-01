
public class Launcher {
    


    public static void main(String[] args) {
        
        AppData.ensureDefaults();
        javafx.application.Application.launch(MainApp.class, args);
    }
}
