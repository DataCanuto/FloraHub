package florahub.backend.App.plant;

/**
 * A imagem foi recebida, mas a IA não encontrou uma planta visível nela.
 */
public class PlantNotIdentifiedException extends RuntimeException {

    public PlantNotIdentifiedException(String message) {
        super(message);
    }
}
