package cl.duoc.orfebreria;

import cl.duoc.orfebreria.controller.MainController;
import cl.duoc.orfebreria.dao.JoyaDAOImpl;
import cl.duoc.orfebreria.dao.JoyaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        JoyaRepository repositorio = new JoyaRepository(new JoyaDAOImpl());
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(repositorio));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Taller de Orfebrería Aurum & Plata — Registro de joyas");
        stage.setScene(scene);
        stage.show();
    }
}
