package siplab;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import siplab.view.LoginForm;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            new LoginForm().setVisible(true);
        });
    }
}
