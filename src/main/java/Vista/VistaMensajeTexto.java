package Vista;

import javax.swing.JOptionPane;

public class VistaMensajeTexto{
    public void Mensaje(java.awt.Component parent, String mensaje, String titulo, String tipo) {
        int messageType = JOptionPane.INFORMATION_MESSAGE; // por defecto

        if (tipo != null) {
            switch (tipo.toLowerCase()) {
                case "error":
                    messageType = JOptionPane.ERROR_MESSAGE;
                    break;
                case "warning":
                    messageType = JOptionPane.WARNING_MESSAGE;
                    break;
                case "pregunta":
                    messageType = JOptionPane.QUESTION_MESSAGE;
                    break;
                case "info":
                    messageType = JOptionPane.INFORMATION_MESSAGE;
                default:
                    messageType = JOptionPane.INFORMATION_MESSAGE;
                    break;
            }
        }

        JOptionPane.showMessageDialog(parent, mensaje, titulo, messageType);
    }
}
