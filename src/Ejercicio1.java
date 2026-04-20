import java.util.Collections;
import java.util.Scanner;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class Ejercicio1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String url = "jdbc:oracle:thin:@localhost:1521:xe";
        String usuario = "RIBERA";
        String contraseña = "ribera";

        try (Connection conn = DriverManager.getConnection(url, usuario, contraseña)) {
            conn.setAutoCommit(false);



            int numeroEtapa = 1;
            String sqlMax = "SELECT MAX(numero) AS max_etapa FROM ETAPA";
            Statement stMax = conn.createStatement();
            ResultSet rsMax = stMax.executeQuery(sqlMax);

            if (rsMax.next()) {
                int max = rsMax.getInt("max_etapa");
                numeroEtapa = max + 1;

            }

            System.out.println("Número de etapa generado: " + numeroEtapa);



            System.out.println("Vamos a insertar una nueva etapa");

            System.out.println("Origen: ");
            String origen = sc.next();
            System.out.println("Destino: ");
            String destino = sc.next();
            System.out.println("Distancia en kilometros: ");
            int distancia = sc.nextInt();
            System.out.println("Fecha YYYY-MM-DD: ");
            String fecha = sc.next();


            String sqlEtapa = "INSERT INTO ETAPA VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psEtapa = conn.prepareStatement(sqlEtapa);
            psEtapa.setInt(1, numeroEtapa);
            psEtapa.setString(2, origen);
            psEtapa.setString(3, destino);
            psEtapa.setDouble(4, distancia);
            psEtapa.setDate(5, Date.valueOf(fecha));
            psEtapa.executeUpdate();

            //Saco los ciclista y los almaceno en una Lista
            String sqlCiclistas = "SELECT id_ciclista FROM CICLISTA";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sqlCiclistas);

            List<Integer> ciclistas = new ArrayList<>();
            while (rs.next()) {
                ciclistas.add(rs.getInt("id_ciclista"));
            }

            //Reordeno las posiciones para que no se repitan
            List<Integer> posiciones = new ArrayList<>();
            for (int i = 1; i <= ciclistas.size(); i++) {
                posiciones.add(i);
            }
            Collections.shuffle(posiciones);

            String sqlPart = "INSERT INTO PARTICIPACION VALUES (?, ?, ?, ?)";
            PreparedStatement psPart = conn.prepareStatement(sqlPart);

            for (int i = 0; i < ciclistas.size(); i++) {
                int idCiclista = ciclistas.get(i);
                int posicion = posiciones.get(i);
                int puntos = calcularPuntos(posicion);

                psPart.setInt(1, numeroEtapa);
                psPart.setInt(2, idCiclista);
                psPart.setInt(3, posicion);
                psPart.setInt(4, puntos);
                psPart.executeUpdate();
            }

            conn.commit();

            System.out.println("✔ Etapa registrada correctamente.");
            System.out.println("Resumen:");
            System.out.println("Etapa: " + numeroEtapa);
            System.out.println("Ciclistas: " + ciclistas.size());
            System.out.println("Fecha: " + fecha);









        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }

    public static int calcularPuntos(int posicion) {
        switch (posicion) {
            case 1: return 100;
            case 2: return 90;
            case 3: return 80;
            case 4: return 70;
            case 5: return 60;
            default: return 0;
        }
    }
}

