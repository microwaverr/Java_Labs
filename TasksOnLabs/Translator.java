interface TranslatorApp {
    void translate();
}

class App implements TranslatorApp {
    @Override
    public void translate() {
        System.out.println("Слово было переведено\n");
    }
}

interface ConnectorToServer{
    void connect();
}

class Server implements ConnectorToServer {
    private TranslatorApp translatorApp;

    public Server(TranslatorApp translatorApp) {
        this.translatorApp = translatorApp;
    }

    @Override
    public void connect() {
        translatorApp.translate();
    }
}

public class Translator {
    public static void main(String[] args) {
        TranslatorApp app = new App();

        ConnectorToServer adapter = new Server(app);

        adapter.connect();
    }
}