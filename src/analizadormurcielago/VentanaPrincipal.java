package analizadormurcielago;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.datatransfer.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Universidad Mariano Galvez - Programacion II
 * Actividad: Aplicaciones JAVA Escritorio
 * Analizador de cadenas + Clave Murcielago
 */
public class VentanaPrincipal extends JFrame {

    // Area principal de texto y area de resultado del cifrado
    private JTextArea textArea;
    private JTextArea murcielagoArea;

    // Etiquetas de valores (columna izquierda)
    private JLabel valLongitud, valTotalPalabras, valPrimeraLetra, valUltimaLetra,
                   valLetraCentral, valPrimeraPalabra, valPalabraCentral, valUltimaPalabra;

    // Etiquetas de valores (columna derecha)
    private JLabel valRepA, valRepE, valRepI, valRepO, valRepU, valPares, valImpares;

    // Manejo de archivo actual (para Guardar vs Guardar como)
    private File archivoActual = null;

    // Para la funcion Buscar (recuerda la ultima posicion encontrada)
    private int ultimaPosicionBusqueda = 0;

    public VentanaPrincipal() {
        setTitle("PROGRAMACION II");
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(crearMenuBar());

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // ---- Panel superior: titulo, instruccion, textarea y boton ----
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));

        JLabel lblTitulo = new JLabel("MANEJO DE CADENAS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel lblInstruccion = new JLabel("Ingrese un texto o abra un archivo");

        textArea = new JTextArea(8, 50);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollTexto = new JScrollPane(textArea);

        JButton btnProcesar = new JButton("Procesar");
        btnProcesar.addActionListener(e -> procesarTexto());
        JPanel panelBoton = new JPanel();
        panelBoton.add(btnProcesar);

        JPanel panelTextoCompleto = new JPanel(new BorderLayout(5, 5));
        panelTextoCompleto.add(lblInstruccion, BorderLayout.NORTH);
        panelTextoCompleto.add(scrollTexto, BorderLayout.CENTER);
        panelTextoCompleto.add(panelBoton, BorderLayout.SOUTH);

        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(panelTextoCompleto, BorderLayout.CENTER);

        // ---- Panel central: estadisticas ----
        JPanel panelStats = crearPanelEstadisticas();

        // ---- Panel inferior: clave murcielago ----
        JPanel panelMurcielago = new JPanel(new BorderLayout(5, 5));
        JLabel lblMurcielago = new JLabel("TRADUCCION A CLAVE MURCIELAGO", SwingConstants.CENTER);
        lblMurcielago.setFont(new Font("Arial", Font.BOLD, 16));
        murcielagoArea = new JTextArea(5, 50);
        murcielagoArea.setEditable(false);
        murcielagoArea.setBackground(Color.WHITE);
        JScrollPane scrollMurcielago = new JScrollPane(murcielagoArea);
        panelMurcielago.add(lblMurcielago, BorderLayout.NORTH);
        panelMurcielago.add(scrollMurcielago, BorderLayout.CENTER);

        // ---- Ensamblar todo ----
        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(panelStats);
        centro.add(Box.createVerticalStrut(10));
        centro.add(panelMurcielago);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(centro, BorderLayout.CENTER);

        add(panelPrincipal, BorderLayout.CENTER);
    }

    // =========================================================
    //  MENU BAR (Archivo / Editar)
    // =========================================================
    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // ---- Menu Archivo ----
        JMenu menuArchivo = new JMenu("Archivo");

        JMenuItem itemAbrir = new JMenuItem("Abrir");
        itemAbrir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        itemAbrir.addActionListener(e -> abrirArchivo());

        JMenuItem itemGuardar = new JMenuItem("Guardar");
        itemGuardar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK));
        itemGuardar.addActionListener(e -> guardarArchivo());

        JMenuItem itemGuardarComo = new JMenuItem("Guardar como");
        itemGuardarComo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0));
        itemGuardarComo.addActionListener(e -> guardarComo());

        menuArchivo.add(itemAbrir);
        menuArchivo.add(itemGuardar);
        menuArchivo.add(itemGuardarComo);

        // ---- Menu Editar ----
        JMenu menuEditar = new JMenu("Editar");

        JMenuItem itemCopiar = new JMenuItem("Copiar");
        itemCopiar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        itemCopiar.addActionListener(e -> textArea.copy());

        JMenuItem itemCortar = new JMenuItem("Cortar");
        itemCortar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        itemCortar.addActionListener(e -> textArea.cut());

        JMenuItem itemPegar = new JMenuItem("Pegar");
        itemPegar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK));
        itemPegar.addActionListener(e -> textArea.paste());

        JMenuItem itemBuscar = new JMenuItem("Buscar");
        itemBuscar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK));
        itemBuscar.addActionListener(e -> buscarPalabra());

        JMenuItem itemReemplazar = new JMenuItem("Reemplazar");
        itemReemplazar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        itemReemplazar.addActionListener(e -> reemplazarPalabra());

        menuEditar.add(itemCopiar);
        menuEditar.add(itemCortar);
        menuEditar.add(itemPegar);
        menuEditar.addSeparator();
        menuEditar.add(itemBuscar);
        menuEditar.add(itemReemplazar);

        menuBar.add(menuArchivo);
        menuBar.add(menuEditar);
        return menuBar;
    }

    // =========================================================
    //  PANEL DE ESTADISTICAS (dos columnas, como en la imagen)
    // =========================================================
    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new GridLayout(8, 4, 10, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        valLongitud = new JLabel("0");
        valTotalPalabras = new JLabel("0");
        valPrimeraLetra = new JLabel("");
        valUltimaLetra = new JLabel("");
        valLetraCentral = new JLabel("");
        valPrimeraPalabra = new JLabel("");
        valPalabraCentral = new JLabel("");
        valUltimaPalabra = new JLabel("");

        valRepA = new JLabel("0");
        valRepE = new JLabel("0");
        valRepI = new JLabel("0");
        valRepO = new JLabel("0");
        valRepU = new JLabel("0");
        valPares = new JLabel("0");
        valImpares = new JLabel("0");

        // Fila 1
        panel.add(new JLabel("Longitud del texto......:"));
        panel.add(valLongitud);
        panel.add(new JLabel("Repeticiones de \"A\", \"a\" o \"á\":"));
        panel.add(valRepA);

        // Fila 2
        panel.add(new JLabel("Total de palabras......:"));
        panel.add(valTotalPalabras);
        panel.add(new JLabel("Repeticiones de \"E\", \"e\" o \"é\":"));
        panel.add(valRepE);

        // Fila 3
        panel.add(new JLabel("Primer letra del texto.:"));
        panel.add(valPrimeraLetra);
        panel.add(new JLabel("Repeticiones de \"I\", \"i\" o \"í\":"));
        panel.add(valRepI);

        // Fila 4
        panel.add(new JLabel("Ultima letra del texto.:"));
        panel.add(valUltimaLetra);
        panel.add(new JLabel("Repeticiones de \"O\", \"o\" o \"ó\":"));
        panel.add(valRepO);

        // Fila 5
        panel.add(new JLabel("Letra central del texto:"));
        panel.add(valLetraCentral);
        panel.add(new JLabel("Repeticiones de \"U\", \"u\" o \"ú\":"));
        panel.add(valRepU);

        // Fila 6
        panel.add(new JLabel("Primera palabra.........:"));
        panel.add(valPrimeraPalabra);
        panel.add(new JLabel("Palabras con cantidad de caracteres par:"));
        panel.add(valPares);

        // Fila 7
        panel.add(new JLabel("Palabra central..........:"));
        panel.add(valPalabraCentral);
        panel.add(new JLabel("Palabras con cantidad de caracteres impar:"));
        panel.add(valImpares);

        // Fila 8
        panel.add(new JLabel("Ultima palabra...........:"));
        panel.add(valUltimaPalabra);
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        return panel;
    }

    // =========================================================
    //  LOGICA: PROCESAR TEXTO
    // =========================================================
    private void procesarTexto() {
        String texto = textArea.getText();

        if (texto == null || texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un texto antes de procesar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int longitud = texto.length();
        valLongitud.setText(String.valueOf(longitud));

        // --- Palabras (separadas por espacios en blanco) ---
        String textoRecortado = texto.trim();
        String[] palabras = textoRecortado.isEmpty() ? new String[0] : textoRecortado.split("\\s+");
        int totalPalabras = palabras.length;
        valTotalPalabras.setText(String.valueOf(totalPalabras));

        // --- Primer/ultima/central letra ---
        char primeraLetra = texto.charAt(0);
        char ultimaLetra = texto.charAt(longitud - 1);
        char letraCentral = texto.charAt((longitud - 1) / 2);

        valPrimeraLetra.setText(String.valueOf(primeraLetra));
        valUltimaLetra.setText(String.valueOf(ultimaLetra));
        valLetraCentral.setText(String.valueOf(letraCentral));

        // --- Primera/ultima/central palabra ---
        if (totalPalabras > 0) {
            valPrimeraPalabra.setText(palabras[0]);
            valUltimaPalabra.setText(palabras[totalPalabras - 1]);
            valPalabraCentral.setText(palabras[(totalPalabras - 1) / 2]);
        } else {
            valPrimeraPalabra.setText("");
            valUltimaPalabra.setText("");
            valPalabraCentral.setText("");
        }

        // --- Repeticiones de vocales (A E I O U, con o sin tilde) ---
        int repA = 0, repE = 0, repI = 0, repO = 0, repU = 0;
        for (char c : texto.toCharArray()) {
            char base = quitarAcento(Character.toUpperCase(c));
            switch (base) {
                case 'A': repA++; break;
                case 'E': repE++; break;
                case 'I': repI++; break;
                case 'O': repO++; break;
                case 'U': repU++; break;
                default: break;
            }
        }
        valRepA.setText(String.valueOf(repA));
        valRepE.setText(String.valueOf(repE));
        valRepI.setText(String.valueOf(repI));
        valRepO.setText(String.valueOf(repO));
        valRepU.setText(String.valueOf(repU));

        // --- Palabras con cantidad de caracteres par / impar ---
        int pares = 0, impares = 0;
        for (String p : palabras) {
            if (p.length() % 2 == 0) pares++;
            else impares++;
        }
        valPares.setText(String.valueOf(pares));
        valImpares.setText(String.valueOf(impares));

        // --- Traduccion a clave murcielago ---
        murcielagoArea.setText(aClaveMurcielago(texto));
    }

    // =========================================================
    //  CIFRADO "CLAVE MURCIELAGO"
    //  Palabra clave: M U R C I E L A G O  ->  0 1 2 3 4 5 6 7 8 9
    //  Las letras que no estan en MURCIELAGO se dejan igual.
    // =========================================================
    private String aClaveMurcielago(String texto) {
        final String CLAVE = "MURCIELAGO";
        Map<Character, Character> mapa = new HashMap<>();
        for (int i = 0; i < CLAVE.length(); i++) {
            mapa.put(CLAVE.charAt(i), Character.forDigit(i, 10));
        }

        StringBuilder resultado = new StringBuilder();
        for (char c : texto.toCharArray()) {
            char base = quitarAcento(Character.toUpperCase(c));
            if (mapa.containsKey(base)) {
                resultado.append(mapa.get(base));
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }

    // Normaliza vocales con tilde/dieresis a su vocal simple (en mayuscula)
    private char quitarAcento(char c) {
        switch (c) {
            case 'Á': return 'A';
            case 'É': return 'E';
            case 'Í': return 'I';
            case 'Ó': return 'O';
            case 'Ú': return 'U';
            case 'Ü': return 'U';
            default: return c;
        }
    }

    // =========================================================
    //  MANEJO DE ARCHIVOS
    // =========================================================
    private void abrirArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Abrir archivo de texto");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));

        int seleccion = chooser.showOpenDialog(this);
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            try {
                String contenido = new String(Files.readAllBytes(archivo.toPath()), StandardCharsets.UTF_8);
                textArea.setText(contenido);
                archivoActual = archivo;
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo abrir el archivo:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarArchivo() {
        if (archivoActual != null) {
            // El texto vino de un archivo -> se sobreescribe
            escribirEnArchivo(archivoActual);
        } else {
            // No hay archivo de origen -> se comporta como "Guardar como"
            guardarComo();
        }
    }

    private void guardarComo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar como");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));

        int seleccion = chooser.showSaveDialog(this);
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".txt")) {
                archivo = new File(archivo.getAbsolutePath() + ".txt");
            }
            escribirEnArchivo(archivo);
            archivoActual = archivo;
        }
    }

    private void escribirEnArchivo(File archivo) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            writer.write(textArea.getText());
            JOptionPane.showMessageDialog(this, "Archivo guardado correctamente.",
                    "Guardar", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    //  BUSCAR Y REEMPLAZAR
    // =========================================================
    private void buscarPalabra() {
        String palabra = JOptionPane.showInputDialog(this, "Ingrese la palabra a buscar:", "Buscar", JOptionPane.PLAIN_MESSAGE);
        if (palabra == null || palabra.isEmpty()) return;

        String texto = textArea.getText();
        int indice = texto.indexOf(palabra, ultimaPosicionBusqueda);

        if (indice == -1 && ultimaPosicionBusqueda > 0) {
            // Reiniciar la busqueda desde el principio
            indice = texto.indexOf(palabra, 0);
        }

        if (indice >= 0) {
            textArea.requestFocus();
            textArea.select(indice, indice + palabra.length());
            ultimaPosicionBusqueda = indice + palabra.length();
        } else {
            JOptionPane.showMessageDialog(this, "No se encontro la palabra \"" + palabra + "\".",
                    "Buscar", JOptionPane.INFORMATION_MESSAGE);
            ultimaPosicionBusqueda = 0;
        }
    }

    private void reemplazarPalabra() {
        String buscar = JOptionPane.showInputDialog(this, "Palabra a buscar:", "Reemplazar", JOptionPane.PLAIN_MESSAGE);
        if (buscar == null || buscar.isEmpty()) return;

        String reemplazo = JOptionPane.showInputDialog(this, "Reemplazar por:", "Reemplazar", JOptionPane.PLAIN_MESSAGE);
        if (reemplazo == null) return;

        String texto = textArea.getText();
        if (!texto.contains(buscar)) {
            JOptionPane.showMessageDialog(this, "No se encontro la palabra \"" + buscar + "\".",
                    "Reemplazar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String nuevoTexto = texto.replace(buscar, reemplazo);
        textArea.setText(nuevoTexto);
    }

    // =========================================================
    //  MAIN
    // =========================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new VentanaPrincipal().setVisible(true);
        });
    }
}
