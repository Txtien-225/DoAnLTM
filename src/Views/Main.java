
package Views;

import Models.Student;
import Models.Exam;
import java.io.IOException;

public class Main {

    public static Student student = null;
    public static Exam test = null;
    public static String serverIP = "localhost";
    public static int serverPort = 1234;
    public static String sqlUser = "sa";
    public static String sqlPass = "123";

    public static void main(String[] args) throws IOException {
        
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FormSignIn.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        Theme.apply();
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            new FormSignIn().setVisible(true);
        });
   }
}
