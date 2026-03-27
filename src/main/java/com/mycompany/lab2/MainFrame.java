/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.lab2;

import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.table.DefaultTableModel;


/**
 *
 * @author facev
 * Para este proyecto se hizo uso de postgre
 * El nombre de la base de datos es db_lab_2
 * La contraseña es admin
 * El puerto es el 5432
 */
public class MainFrame extends javax.swing.JFrame {

    // Valores para la conexión a la base de datos (su nombre, URL, Usuario y Contraseña)
    private static final String DB_NAME = "db_lab_2";
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/" + DB_NAME;
    private static final String DB_USER = "postgres";
    private static final String DB_PWD = "admin";
    
    // Objetos utilizados para interactuar con la base de datos
    // (conexión, realizar consultas con y sin parámetros, y recibir los resultados)
    private static Connection conn = null;
    private static Statement query = null;
    private static PreparedStatement p_query = null;
    private static ResultSet result = null;
    
    /**
     * Creates new form MainFrame
     * @throws java.sql.SQLException
     */
    public MainFrame() throws SQLException{
        initComponents();
        conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PWD);
        query = conn.createStatement();
        
        query.execute("CREATE TABLE IF NOT EXISTS Sitios("
                + "s_cod TEXT NOT NULL,"
                + "s_localidad TEXT NOT NULL,"
                + "PRIMARY KEY (s_cod))");
        
        query.execute("CREATE TABLE IF NOT EXISTS Cuadriculas("
                + "Cu_Cod TEXT NOT NULL, "
                + "S_Cod_Dividido TEXT NOT NULL,"
                + "PRIMARY KEY (Cu_Cod),"
                + "FOREIGN KEY (S_Cod_Dividido) REFERENCES Sitios(s_cod))");
        
        query.execute("CREATE TABLE IF NOT EXISTS Cajas("
                + "Ca_Cod TEXT NOT NULL, "
                + "Ca_Fecha DATE NOT NULL,"
                + "Ca_Lugar TEXT NOT NULL,"
                + "PRIMARY KEY (Ca_Cod))");
        
        query.execute("CREATE TABLE IF NOT EXISTS Personas("
                + "P_Dni INTEGER NOT NULL, "
                + "P_Nombre TEXT NOT NULL,"
                + "P_Apellido TEXT NOT NULL,"
                + "P_Email TEXT NOT NULL,"
                + "P_Telefono TEXT NOT NULL,"
                + "PRIMARY KEY (P_Dni))");
        
        query.execute("CREATE TABLE IF NOT EXISTS Objetos("
                + "O_Cod TEXT NOT NULL, "
                + "O_Nombre TEXT NOT NULL, "
                + "O_Tipoextraccion TEXT NOT NULL, "
                + "O_Alto INTEGER NOT NULL, "
                + "O_Largo INTEGER NOT NULL, "
                + "O_Espesor INTEGER NOT NULL, "
                + "O_Peso INTEGER NOT NULL, "
                + "O_Cantidad INTEGER NOT NULL, "
                + "O_Fecharegistro DATE NOT NULL, "
                + "O_Descripcion TEXT NOT NULL, "
                + "O_Origen TEXT NOT NULL, "
                + "CU_Cod_Asocia TEXT NOT NULL, "
                + "CA_Cod_Contiene TEXT NOT NULL, "
                + "P_Dni_Ingresa INTEGER NOT NULL, "
                + "O_Es CHAR(1) NOT NULL, "
                + "PRIMARY KEY (O_Cod), "
                + "FOREIGN KEY (CU_Cod_Asocia) REFERENCES Cuadriculas(CU_Cod), "
                + "FOREIGN KEY (CA_Cod_Contiene) REFERENCES Cajas(Ca_Cod), "
                + "FOREIGN KEY (P_Dni_Ingresa) REFERENCES Personas(P_Dni)) ");
        
        query.execute("CREATE TABLE IF NOT EXISTS Liticos ("
                + "O_cod TEXT NOT NULL,"
                + "L_fechacreacion INTEGER NOT NULL,"
                + "PRIMARY KEY(O_cod),"
                + "FOREIGN KEY (O_cod) REFERENCES Objetos(O_Cod))");
        
        query.execute("CREATE TABLE IF NOT EXISTS Ceramicos ("
                + "O_cod TEXT NOT NULL,"
                + "C_color TEXT NOT NULL,"
                + "PRIMARY KEY(O_cod),"
                + "FOREIGN KEY (O_cod) REFERENCES Objetos(O_Cod))");
        
        primera_ejecucion();
        updateResumen();
        updateTablas();
        mostrarArqueologo();
        updateCajasVacias();
        updatePesos();
        setModel();
    }
    
    public final void primera_ejecucion() throws SQLException{
        File archivoEstado = new File("estado.txt");
        
        if(!archivoEstado.exists()){
            try{
                query = conn.createStatement();
                query.execute("SET datestyle = 'ISO, DMY'");
                
                query = conn.createStatement();

                BufferedReader reader = new BufferedReader(new FileReader(new File("Inserta_Datos 2023.sql")));
                String linea;
                
                while ((linea = reader.readLine()) != null) {
                    if(!(linea.equals("") || linea.charAt(0)=='-')) query.execute(linea);
                }
                reader.close();
                
                query.execute("INSERT INTO Personas (P_Dni, P_Nombre, P_Apellido, P_Email, P_Telefono) values (25544555, 'Rodolphe', 'Rominov', 'rrominovm@sciencedaily.com', '7135986253')");
                
                result = query.executeQuery("SELECT P_DNI FROM PERSONAS WHERE P_NOMBRE='Benji' AND P_APELLIDO='Colchett'");
                deletePerson(resultToString(result));
                
                Files.createFile(Paths.get("estado.txt"));
            }catch(IOException e){
                System.out.println(e);
            }
        }
    }
    
    private void setModel() throws SQLException{
        query = conn.createStatement();
        result = query.executeQuery("SELECT P_DNI FROM PERSONAS");
        
        Vector<String> dni = new Vector<>();
        while(result.next()){
            dni.add(result.getString(1));
        }
        
        o_p.setModel(new DefaultComboBoxModel<>(dni));
        
        result = query.executeQuery("SELECT CU_COD FROM CUADRICULAS");
        
        Vector<String> cuadriculas = new Vector<>();
        while(result.next()){
            cuadriculas.add(result.getString(1));
        }
        
        o_cu.setModel(new DefaultComboBoxModel<>(cuadriculas));
        
        result = query.executeQuery("SELECT CA_COD FROM CAJAS");
        
        Vector<String> cajas = new Vector<>();
        while(result.next()){
            cajas.add(result.getString(1));
        }
        
        o_ca.setModel(new DefaultComboBoxModel<>(cajas));
        detallesCajas.setModel(new DefaultComboBoxModel<>(cajas));
    }
    
    private void updateResumen() throws SQLException {
        query = conn.createStatement();
        
        result = query.executeQuery("SELECT COUNT(PERSONAS) FROM PERSONAS");
        cantPersonas.setText(resultToString(result));

        result = query.executeQuery("SELECT COUNT(CAJAS) FROM CAJAS");
        cantCajas.setText(resultToString(result));
        
        result = query.executeQuery("SELECT COUNT(CUADRICULAS) FROM CUADRICULAS");
        cantCuadriculas.setText(resultToString(result));
        
        result = query.executeQuery("SELECT COUNT(OBJETOS) FROM OBJETOS");
        cantObjetos.setText(resultToString(result));
        
        result = query.executeQuery("SELECT COUNT(LITICOS) FROM LITICOS");
        cantLiticos.setText(resultToString(result));
        
        result = query.executeQuery("SELECT COUNT(CERAMICOS) FROM CERAMICOS");
        cantCeramicos.setText(resultToString(result));            
    }
    
    private void updateTablas() throws SQLException{
        query = conn.createStatement();
        result = query.executeQuery("SELECT * FROM PERSONAS");
        tablaPersonas.setModel(resultToTable(result));
        
        result = query.executeQuery("SELECT * FROM CAJAS");
        tablaCajas.setModel(resultToTable(result));
    }
    
    private void updateCajasVacias() throws SQLException{
        query = conn.createStatement();
        result = query.executeQuery("SELECT CA_COD, CA_LUGAR FROM CAJAS WHERE CA_COD NOT IN (SELECT CA_COD_CONTIENE FROM OBJETOS)");
        
        cajasVaciasTabla.setModel(resultToTable(result));
    }
    
    private void updatePesos() throws SQLException{
        query = conn.createStatement();
        result = query.executeQuery("SELECT MAX(O_PESO) FROM OBJETOS");
        pesoMax.setText(resultToString(result));
        
        query = conn.createStatement();
        result = query.executeQuery("SELECT MIN(O_PESO) FROM OBJETOS");
        pesoMin.setText(resultToString(result));
        
        query = conn.createStatement();
        result = query.executeQuery("SELECT AVG(O_PESO) FROM OBJETOS");
        pesoProm.setText(resultToString(result));
        
        query = conn.createStatement();
        result = query.executeQuery("SELECT CA_COD_CONTIENE, SUM(O_PESO) FROM OBJETOS GROUP BY CA_COD_CONTIENE");
        
        Vector<String> colum = new Vector<>();
        colum.add("Caja");
        colum.add("Peso");
        
        Vector<Vector<Object>> data = new Vector<Vector<Object>>();
        while (result.next()) {
            Vector<Object> vector = new Vector<Object>();
            for (int columnIndex = 1; columnIndex <= result.getMetaData().getColumnCount(); columnIndex++) {
                vector.add(result.getObject(columnIndex));
            }
            data.add(vector);
        }
        
        pesoCajas.setModel(new DefaultTableModel(data, colum){
            @Override
            public boolean isCellEditable(int row, int column) {
               return false;
            }
        });
    }
    
    private void mostrarArqueologo() throws SQLException{
        query = conn.createStatement();
        result = query.executeQuery("select p_nombre, p_apellido, COUNT(p_dni_ingresa) FROM personas, objetos where p_dni = p_dni_ingresa GROUP BY p_nombre,p_apellido ORDER BY p_apellido");
        
        tablaArqueologos.setModel(resultToTable(result));
    }
    
    private void deletePerson(String id) throws SQLException{
        p_query = conn.prepareStatement("SELECT O_COD FROM OBJETOS WHERE P_DNI_INGRESA = ?");
        p_query.setInt(1, Integer.parseInt(id));
        result = p_query.executeQuery();
        
        if(result.next()){
            p_query = conn.prepareStatement("DELETE FROM LITICOS WHERE O_COD IN (SELECT O_COD FROM OBJETOS WHERE P_DNI_INGRESA = ?)");
            p_query.setInt(1, Integer.parseInt(id));
            p_query.execute();
            
            p_query = conn.prepareStatement("DELETE FROM CERAMICOS WHERE O_COD IN (SELECT O_COD FROM OBJETOS WHERE P_DNI_INGRESA=?)");
            p_query.setInt(1, Integer.parseInt(id));
            p_query.execute();
            
            p_query = conn.prepareStatement("DELETE FROM OBJETOS WHERE P_DNI_INGRESA=?");
            p_query.setInt(1, Integer.parseInt(id));
            p_query.execute();
        }
        
        p_query = conn.prepareStatement("DELETE FROM PERSONAS WHERE P_DNI = ?");
        p_query.setInt(1, Integer.parseInt(id));
        p_query.execute();
    }
    
    private String resultToString(ResultSet result)throws SQLException{
        String value = "";
        
        while(result.next()){
            value = result.getString(1);
        }
        
        return value;
    }

    private static DefaultTableModel resultToTable(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();

        Vector<String> columnNames = new Vector<String>();
        int columnCount = metaData.getColumnCount();
        for (int column = 1; column <= columnCount; column++) {
            columnNames.add(metaData.getColumnName(column));
        }

        Vector<Vector<Object>> data = new Vector<Vector<Object>>();
        while (rs.next()) {
            Vector<Object> vector = new Vector<Object>();
            for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
                vector.add(rs.getObject(columnIndex));
            }
            data.add(vector);
        }

        return new DefaultTableModel(data, columnNames){
            @Override
            public boolean isCellEditable(int row, int column) {
               return false;
            }
        };
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaCajas = new javax.swing.JTable();
        cantCajas = new javax.swing.JTextField();
        cantPersonas = new javax.swing.JTextField();
        cantCuadriculas = new javax.swing.JTextField();
        cantObjetos = new javax.swing.JTextField();
        cantLiticos = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaPersonas = new javax.swing.JTable();
        pesoMin = new javax.swing.JTextField();
        pesoProm = new javax.swing.JTextField();
        pesoMax = new javax.swing.JTextField();
        jScrollPane6 = new javax.swing.JScrollPane();
        pesoCajas = new javax.swing.JTable();
        cantCeramicos = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablaArqueologos = new javax.swing.JTable();
        jScrollPane5 = new javax.swing.JScrollPane();
        cajasVaciasTabla = new javax.swing.JTable();
        jLabel26 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        o_p = new javax.swing.JComboBox<>();
        o_tipo = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        o_origen = new javax.swing.JTextField();
        o_extra = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        o_cant = new javax.swing.JSpinner();
        jLabel22 = new javax.swing.JLabel();
        o_espesor = new javax.swing.JSpinner();
        o_altura = new javax.swing.JSpinner();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        o_largo = new javax.swing.JSpinner();
        jLabel25 = new javax.swing.JLabel();
        o_peso = new javax.swing.JSpinner();
        o_cu = new javax.swing.JComboBox<>();
        jLabel24 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        o_desc = new javax.swing.JTextArea();
        jLabel23 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        o_nombre = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        o_cod = new javax.swing.JTextField();
        o_ca = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        calendarioObjetos = new com.toedter.calendar.JCalendar();
        jPanel8 = new javax.swing.JPanel();
        fecha1 = new com.toedter.calendar.JCalendar();
        fecha2 = new com.toedter.calendar.JCalendar();
        jScrollPane8 = new javax.swing.JScrollPane();
        busquedaFecha = new javax.swing.JTable();
        jLabel27 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tablaObjetos = new javax.swing.JTable();
        detallesCajas = new javax.swing.JComboBox<>();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setText("Cantidad de personas");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 40, -1, -1));

        jLabel2.setText("Cantidad de cajas");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 40, -1, -1));

        jLabel3.setText("Cantidad de cuadriculas");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 100, -1, -1));

        jLabel4.setText("Cantidad de objetos");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 100, -1, -1));

        jLabel5.setText("Cantidad de liticos");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 160, -1, -1));

        jLabel6.setText("Cantidad de ceramicos");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 160, -1, -1));

        tablaCajas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "", "", ""
            }
        ));
        jScrollPane2.setViewportView(tablaCajas);

        jPanel1.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 360, 350, 200));

        cantCajas.setEditable(false);
        cantCajas.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(cantCajas, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 60, 140, -1));

        cantPersonas.setEditable(false);
        cantPersonas.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(cantPersonas, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 60, 140, -1));

        cantCuadriculas.setEditable(false);
        cantCuadriculas.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(cantCuadriculas, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 120, 140, -1));

        cantObjetos.setEditable(false);
        cantObjetos.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(cantObjetos, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 120, 140, -1));

        cantLiticos.setEditable(false);
        cantLiticos.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(cantLiticos, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, 140, -1));

        jLabel10.setText("Peso promedio de objeto");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 280, -1, -1));

        jLabel8.setText("Peso máximo de objeto");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 220, -1, -1));

        jLabel9.setText("Peso minimo de objeto");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 220, -1, -1));

        tablaPersonas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "", "", " ", "", ""
            }
        ));
        jScrollPane1.setViewportView(tablaPersonas);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 60, 550, 200));

        pesoMin.setEditable(false);
        pesoMin.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(pesoMin, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 240, 140, -1));

        pesoProm.setEditable(false);
        pesoProm.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(pesoProm, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 300, 140, -1));

        pesoMax.setEditable(false);
        pesoMax.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(pesoMax, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 240, 140, -1));

        pesoCajas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "", ""
            }
        ));
        jScrollPane6.setViewportView(pesoCajas);

        jPanel1.add(jScrollPane6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 360, 310, 200));

        cantCeramicos.setEditable(false);
        cantCeramicos.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.add(cantCeramicos, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 180, 140, -1));

        tablaArqueologos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "", "", ""
            }
        ));
        jScrollPane3.setViewportView(tablaArqueologos);

        jPanel1.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 360, 370, 200));

        cajasVaciasTabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "", ""
            }
        ));
        jScrollPane5.setViewportView(cajasVaciasTabla);

        jPanel1.add(jScrollPane5, new org.netbeans.lib.awtextra.AbsoluteConstraints(1020, 60, 170, 200));

        jLabel26.setText("Detalle de personas");
        jPanel1.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 40, -1, -1));

        jLabel28.setText("Cajas vacias");
        jPanel1.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(1020, 40, -1, -1));

        jLabel29.setText("Peso de cajas");
        jPanel1.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 340, -1, -1));

        jLabel30.setText("Detalles de cajas");
        jPanel1.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 340, -1, -1));

        jLabel31.setText("Detalles arqueologos");
        jPanel1.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 340, -1, -1));

        jTabbedPane1.addTab("Resumen", jPanel1);

        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel12.setText("Nombre");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 40, -1, -1));

        jButton2.setText("Cargar");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel3.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1000, 440, 140, -1));

        o_p.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(o_p, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 60, 140, -1));

        o_tipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "L", "C" }));
        jPanel3.add(o_tipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 280, 140, -1));

        jLabel13.setText("Tipo de extracción");
        jPanel3.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 40, -1, -1));
        jPanel3.add(o_origen, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 60, 140, -1));
        jPanel3.add(o_extra, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 60, 140, -1));

        jLabel11.setText("Código de objeto");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, -1, -1));
        jPanel3.add(o_cant, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 280, 140, -1));

        jLabel22.setText("Cdigo de cuadricula");
        jPanel3.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 190, -1, -1));
        jPanel3.add(o_espesor, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 140, 140, -1));
        jPanel3.add(o_altura, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 140, 140, -1));

        jLabel14.setText("Alto del objeto");
        jPanel3.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 120, -1, -1));

        jLabel15.setText("Largo del objeto");
        jPanel3.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 190, -1, -1));
        jPanel3.add(o_largo, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 210, 140, -1));

        jLabel25.setText("Tipo");
        jPanel3.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 260, -1, -1));
        jPanel3.add(o_peso, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 210, 140, -1));

        o_cu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(o_cu, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 210, 140, -1));

        jLabel24.setText("DNI de quien lo ingresa");
        jPanel3.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 40, -1, -1));

        o_desc.setColumns(20);
        o_desc.setLineWrap(true);
        o_desc.setRows(5);
        jScrollPane7.setViewportView(o_desc);

        jPanel3.add(jScrollPane7, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 140, 389, 100));

        jLabel23.setText("Codigo de caja");
        jPanel3.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 120, -1, -1));

        jLabel19.setText("Fecha de registro");
        jPanel3.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 260, -1, -1));

        jLabel17.setText("Ingrese peso");
        jPanel3.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 190, -1, -1));

        jLabel20.setText("Descripción");
        jPanel3.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 120, -1, -1));
        jPanel3.add(o_nombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 60, 140, -1));

        jLabel21.setText("Origen");
        jPanel3.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 40, -1, -1));

        jLabel16.setText("Espesor");
        jPanel3.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 120, -1, -1));
        jPanel3.add(o_cod, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 60, 140, -1));

        o_ca.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(o_ca, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 140, 140, -1));

        jLabel18.setText("Cantidad");
        jPanel3.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 260, -1, -1));

        calendarioObjetos.setForeground(new java.awt.Color(51, 51, 51));
        calendarioObjetos.setDecorationBackgroundColor(new java.awt.Color(235, 235, 235));
        calendarioObjetos.setDecorationBackgroundVisible(false);
        calendarioObjetos.setMaximumSize(new java.awt.Dimension(200, 150));
        calendarioObjetos.setSundayForeground(new java.awt.Color(0, 0, 0));
        calendarioObjetos.setWeekOfYearVisible(false);
        calendarioObjetos.setWeekdayForeground(new java.awt.Color(0, 0, 0));
        jPanel3.add(calendarioObjetos, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 290, 390, 220));

        jTabbedPane1.addTab("Ingresar Objeto", jPanel3);

        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        fecha1.setDecorationBackgroundVisible(false);
        fecha1.setSundayForeground(new java.awt.Color(0, 0, 0));
        fecha1.setWeekOfYearVisible(false);
        fecha1.setWeekdayForeground(new java.awt.Color(51, 51, 51));
        jPanel8.add(fecha1, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 60, 360, 220));

        fecha2.setDecorationBackgroundVisible(false);
        fecha2.setSundayForeground(new java.awt.Color(0, 0, 0));
        fecha2.setWeekOfYearVisible(false);
        fecha2.setWeekdayForeground(new java.awt.Color(51, 51, 51));
        jPanel8.add(fecha2, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 280, 360, 220));

        busquedaFecha.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "", ""
            }
        ));
        jScrollPane8.setViewportView(busquedaFecha);

        jPanel8.add(jScrollPane8, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 50, 520, -1));

        jLabel27.setText("Ingrese fechas");
        jPanel8.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 30, -1, -1));

        jButton3.setText("Buscar");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel8.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 500, -1, -1));

        jTabbedPane1.addTab("Busqueda Por Fecha", jPanel8);

        jPanel5.setPreferredSize(new java.awt.Dimension(1230, 475));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setText("Seleccione un codigo de caja");
        jPanel5.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 40, -1, -1));

        tablaObjetos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "", "", "", "", "", "", "", "", "", "", "", "", "", "", ""
            }
        ));
        jScrollPane4.setViewportView(tablaObjetos);

        jPanel5.add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 160, 1130, 290));

        detallesCajas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                detallesCajasActionPerformed(evt);
            }
        });
        jPanel5.add(detallesCajas, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 70, -1, -1));

        jButton4.setText("Borrar caja");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel5.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 120, -1, -1));

        jTabbedPane1.addTab("Operar Cajas", jPanel5);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1231, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 619, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        try{
            p_query = conn.prepareStatement("SELECT O_COD, O_NOMBRE FROM OBJETOS WHERE O_FECHAREGISTRO BETWEEN ? AND ?");

            java.sql.Date date1 = new java.sql.Date(fecha1.getCalendar().getTimeInMillis());
            java.sql.Date date2 = new java.sql.Date(fecha2.getCalendar().getTimeInMillis());

            if(fecha1.getCalendar().getTimeInMillis()<= fecha2.getCalendar().getTimeInMillis()){
                p_query.setDate(1,date1);
                p_query.setDate(2, date2);
            }else{
                p_query.setDate(1,date2);
                p_query.setDate(2, date1);
            }

            result = p_query.executeQuery();

            busquedaFecha.setModel(resultToTable(result));
        }catch(SQLException e){
            Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, e);
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        try{
            if(o_nombre.getText().trim().equals("") ||
                o_desc.getText().trim().equals("") ||
                o_origen.getText().trim().equals("")||
                o_cod.getText().trim().equals("")||
                o_extra.getText().trim().equals("")||
                (Integer)o_peso.getValue()<=0||
                (Integer)o_altura.getValue()<=0||
                (Integer)o_cant.getValue()<=0||
                (Integer)o_largo.getValue()<=0||
                (Integer)o_peso.getValue()<=0){

                JOptionPane.showMessageDialog(jTabbedPane1, "Faltan datos por cargar");

            }else{
                p_query = conn.prepareStatement("SELECT * FROM OBJETOS WHERE O_COD=?");
                p_query.setString(1, o_cod.getText());
                result = p_query.executeQuery();

                if(result.next()){
                    JOptionPane.showMessageDialog(jTabbedPane1, "Ya existe un objeto con ese código");
                }else{
                    java.sql.Date date = new java.sql.Date(calendarioObjetos.getCalendar().getTimeInMillis());

                    p_query = conn.prepareStatement("INSERT INTO OBJETOS VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
                    p_query.setString(1, o_cod.getText());
                    p_query.setString(2, o_nombre.getText());
                    p_query.setString(3, o_extra.getText());
                    p_query.setInt(4, (Integer)o_altura.getValue());
                    p_query.setInt(5, (Integer)o_largo.getValue());
                    p_query.setInt(6, (Integer)o_espesor.getValue());
                    p_query.setInt(7, (Integer)o_peso.getValue());
                    p_query.setInt(8, (Integer)o_cant.getValue());
                    p_query.setDate(9, date);
                    p_query.setString(10, o_desc.getText());
                    p_query.setString(11, o_origen.getText());
                    p_query.setString(12, o_cu.getSelectedItem().toString());
                    p_query.setString(13, o_ca.getSelectedItem().toString());
                    p_query.setInt(14, Integer.parseInt(o_p.getSelectedItem().toString()));
                    p_query.setString(15, o_tipo.getSelectedItem().toString());

                    if(p_query.executeUpdate()==1){
                        JOptionPane.showMessageDialog(jTabbedPane1, "Objeto cargado correctamente");
                        updateResumen();
                        updateTablas();
                        mostrarArqueologo();
                        updateCajasVacias();
                        updatePesos();
                        setModel();
                    }
                }
            }
        }catch(SQLException e){
            Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, e);
            JOptionPane.showMessageDialog(jTabbedPane1, "Error al cargar el objeto");
        }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        try{
            p_query = conn.prepareStatement("DELETE FROM LITICOS WHERE O_COD IN (SELECT O_COD FROM OBJETOS WHERE CA_COD_CONTIENE = ?)");
            p_query = conn.prepareStatement("DELETE FROM CUADRICULAS WHERE O_COD IN (SELECT O_COD FROM OBJETOS WHERE CA_COD_CONTIENE = ?)");
            p_query = conn.prepareStatement("DELETE FROM OBJETOS WHERE CA_COD_CONTIENE = ?");

            p_query = conn.prepareStatement("SELECT * FROM OBJETOS WHERE CA_COD_CONTIENE = ?");
            p_query.setString(1, detallesCajas.getSelectedItem().toString());
            result = p_query.executeQuery();

            if(result.next()){
                int confirmado = JOptionPane.showConfirmDialog(jTabbedPane1, "Esta caja tiene objetos dentro. Se eliminaran los objetos también. ¿Desea continuar?");

                if(JOptionPane.OK_OPTION == confirmado){
                    p_query = conn.prepareStatement("DELETE FROM LITICOS WHERE O_COD IN (SELECT O_COD FROM OBJETOS WHERE CA_COD_CONTIENE = ?)");
                    p_query.setString(1, detallesCajas.getSelectedItem().toString());
                    p_query.execute();

                    p_query = conn.prepareStatement("DELETE FROM CERAMICOS WHERE O_COD IN (SELECT O_COD FROM OBJETOS WHERE CA_COD_CONTIENE = ?)");
                    p_query.setString(1, detallesCajas.getSelectedItem().toString());
                    p_query.execute();

                    p_query = conn.prepareStatement("DELETE FROM OBJETOS WHERE CA_COD_CONTIENE = ?");
                    p_query.setString(1, detallesCajas.getSelectedItem().toString());
                    p_query.execute();

                    p_query = conn.prepareStatement("DELETE FROM CAJAS WHERE CA_COD = ?");
                    p_query.setString(1, detallesCajas.getSelectedItem().toString());

                    if(p_query.executeUpdate()>0){
                        JOptionPane.showMessageDialog(jTabbedPane1, "Caja eliminada correctamente");

                        updateResumen();
                        updateTablas();
                        mostrarArqueologo();
                        updateCajasVacias();
                        updatePesos();
                        setModel();

                        detallesCajas.setSelectedIndex(0);
                    }
                }
            }else{
                int confirmado = JOptionPane.showConfirmDialog(jTabbedPane1, "¿Está seguro de eliminar esta caja?");

                if(JOptionPane.OK_OPTION == confirmado){
                    p_query = conn.prepareStatement("DELETE FROM CAJAS WHERE CA_COD = ?");
                    p_query.setString(1, detallesCajas.getSelectedItem().toString());

                    if(p_query.executeUpdate()>0){
                        JOptionPane.showMessageDialog(jTabbedPane1, "Caja eliminada correctamente");

                        updateResumen();
                        updateTablas();
                        mostrarArqueologo();
                        updateCajasVacias();
                        updatePesos();
                        setModel();

                        detallesCajas.setSelectedIndex(0);
                    }
                }
            }

        }catch(SQLException e){
            Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, e);
        }
    }//GEN-LAST:event_jButton4ActionPerformed

    private void detallesCajasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_detallesCajasActionPerformed
        if(detallesCajas.getSelectedItem().toString().trim().equals("")){
            return;
        }

        try{
            p_query = conn.prepareStatement("SELECT * FROM OBJETOS WHERE CA_Cod_Contiene=?");
            p_query.setString(1, detallesCajas.getSelectedItem().toString());
            result = p_query.executeQuery();

            tablaObjetos.setModel(resultToTable(result));
        }catch(SQLException e){
            System.out.println(e);
        }
    }//GEN-LAST:event_detallesCajasActionPerformed

    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        try {
            UIManager.setLookAndFeel( new FlatMacLightLaf() );
        } catch( UnsupportedLookAndFeelException ex ) {
            System.err.println( "Failed to initialize LaF" );
        }
        
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            try {
                new MainFrame().setVisible(true);
            } catch (SQLException ex) {
                Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable busquedaFecha;
    private javax.swing.JTable cajasVaciasTabla;
    private com.toedter.calendar.JCalendar calendarioObjetos;
    private javax.swing.JTextField cantCajas;
    private javax.swing.JTextField cantCeramicos;
    private javax.swing.JTextField cantCuadriculas;
    private javax.swing.JTextField cantLiticos;
    private javax.swing.JTextField cantObjetos;
    private javax.swing.JTextField cantPersonas;
    private javax.swing.JComboBox<String> detallesCajas;
    private com.toedter.calendar.JCalendar fecha1;
    private com.toedter.calendar.JCalendar fecha2;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JSpinner o_altura;
    private javax.swing.JComboBox<String> o_ca;
    private javax.swing.JSpinner o_cant;
    private javax.swing.JTextField o_cod;
    private javax.swing.JComboBox<String> o_cu;
    private javax.swing.JTextArea o_desc;
    private javax.swing.JSpinner o_espesor;
    private javax.swing.JTextField o_extra;
    private javax.swing.JSpinner o_largo;
    private javax.swing.JTextField o_nombre;
    private javax.swing.JTextField o_origen;
    private javax.swing.JComboBox<String> o_p;
    private javax.swing.JSpinner o_peso;
    private javax.swing.JComboBox<String> o_tipo;
    private javax.swing.JTable pesoCajas;
    private javax.swing.JTextField pesoMax;
    private javax.swing.JTextField pesoMin;
    private javax.swing.JTextField pesoProm;
    private javax.swing.JTable tablaArqueologos;
    private javax.swing.JTable tablaCajas;
    private javax.swing.JTable tablaObjetos;
    private javax.swing.JTable tablaPersonas;
    // End of variables declaration//GEN-END:variables
}
