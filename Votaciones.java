import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;  // Paquetes que contiene herramientas que se utilizaron

class Voto { //Clase voto
    private int id;
    private int votanteid;
    private int candidatoid;
    private String timestamp;

    public Voto() { // Constructor vacio
        this.timestamp = obtenerHoraActual(); // Recibe hora actual
    }

    private String obtenerHoraActual() { //Función para obtener la hora ctual en santiago
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("America/Santiago"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return now.format(formatter);
    }

    public Voto(int id, int votanteid, int candidatoid) { // Constructor con parametros
        this.id = id;
        this.votanteid = votanteid;
        this.candidatoid = candidatoid;
        this.timestamp = obtenerHoraActual();
    }

    public void setId(int id) {  // Get y setter
        this.id = id;
    }
    public int getId() {
        return this.id;
    }
    public void setVotanteId(int votanteid) {
        this.votanteid = votanteid;
    }
    public int getVotanteId() {
        return this.votanteid;
    }
    public void setCandidatoId(int candidatoid) {
        this.candidatoid = candidatoid;
    }
    public int getCandidatoId() {
        return this.candidatoid;
    }
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
    public String getTimestamp() {
        return timestamp;
    }

}


class Candidato { // Clase candidato
    private int idcandidato;
    private String nombre;
    private String partido;
    private Queue<Voto> votosRecibidos = new LinkedList<>();

    public Candidato() {} // Constructor vacio

    public Candidato(int idcandidato, String nombre, String partido) { // Constructor con parametros
        this.idcandidato = idcandidato;
        this.nombre = nombre;
        this.partido = partido;
    }
    // Get y setters
    public void setIdCandidato(int idcandidato) {
        this.idcandidato = idcandidato;
    }
    public int getIdCandidato() {
        return this.idcandidato;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getNombre() {
        return this.nombre;
    }
    public void setPartido(String partido) {
        this.partido = partido;
    }
    public String getPartido() {
        return this.partido;
    }

    // Funcion que agrega voto
    public void agregarVoto(Voto v) {
        votosRecibidos.add(v); // Agregado a cola votosRecibidos del candidato
    }
    public Queue<Voto> getVotosRecibidos() {
        return votosRecibidos;
    }
}



class Votante {  // Clase votante
    private int idVotante;
    private String nombre;
    private boolean yaVoto;

    public Votante() {

    } // Constructor vacio

    public Votante(int idVotante, String nombre, boolean yaVoto) { // Constructor con parametros
        this.idVotante = idVotante;
        this.nombre = nombre;
        this.yaVoto = yaVoto;
    }
    // Get y setters
    public int getIdVotante() {
        return this.idVotante;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getNombre() {
        return this.nombre;
    }
    public boolean getYaVoto() {
        return this.yaVoto;
    }

    // Se verifica booleano si es que persona ya voto
    public void setYaVoto(boolean yaVoto) {
        this.yaVoto = yaVoto;
    }
    public void marcarComoVotado() {
        this.yaVoto = true;
    }
}

class UrnaElectoral{ // Clase UrnaElectoral
    private LinkedList<Candidato> listaCandidatos;
    private Stack<Voto> historialVotos;
    private Queue<Voto> votosReportados;
    private int idCounter;

    public UrnaElectoral() { // Constructor vacio
        listaCandidatos = new LinkedList<>();
        historialVotos = new Stack<>();
        votosReportados = new LinkedList<>();
        idCounter = 1;
    }
    // Funcion creada para comprobar funciones en el main y asi agregar un candidato
    public void agregarCandidato(Candidato c) {
        listaCandidatos.add(c);
    }
    // Verfica si votante ya voto
    public boolean verificarVotante(Votante votante) {
        return votante.getYaVoto();
    }

    // Se registra un voto
    public boolean registrarVoto(Votante votante, int candidatoId) {
        if (verificarVotante(votante)) {
            System.out.println("El votante ya votó, no puede volver a votar.");
            return false;
        }

        Candidato candidato = null;
        for (Candidato c : listaCandidatos) {
            if (c.getIdCandidato() == candidatoId) {
                candidato = c;
                break;
            }
        }

        if (candidato == null) {
            System.out.println("Candidato no encontrado.");
            return false;
        }
// Se crea nuevo voto
        Voto nuevoVoto = new Voto(idCounter++, votante.getIdVotante(), candidatoId);
        candidato.agregarVoto(nuevoVoto);
        historialVotos.push(nuevoVoto);
        votante.marcarComoVotado();
        return true;
    }

    // Se almacena en una cola los votos reportados que no cumplen las condiciones
    public boolean reportarVoto(Candidato candidato, int idVoto) throws IOException {
        Queue<Voto> nuevaCola = new LinkedList<>();
        boolean encontrado = false;

        for (Voto x : candidato.getVotosRecibidos()) {
            if (x.getId() == idVoto && !encontrado) {
                votosReportados.add(x);
                encontrado = true;
            } else {
                nuevaCola.add(x);
            }
        }

        candidato.getVotosRecibidos().clear();
        candidato.getVotosRecibidos().addAll(nuevaCola);

        if (!encontrado) {
            System.out.println("Voto no encontrado en el candidato.");
        }

        return encontrado;
    }

    //Metodo en donde se obtienen los resultados totales de las votaciones
    public String obtenerResultados() {
        StringBuilder resultados = new StringBuilder();
        for (Candidato c : listaCandidatos) {
            resultados.append("--Candidato: ")
                    .append(c.getNombre())
                    .append(" --Partido: ")
                    .append(c.getPartido())
                    .append(" --Votos: ")
                    .append(c.getVotosRecibidos().size());
        }
        return resultados.toString();
    }
    public LinkedList<Candidato> getListaCandidatos() {
        return listaCandidatos;
    }

}
public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader bR = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bW = new BufferedWriter(new OutputStreamWriter(System.out));
        UrnaElectoral urna = new UrnaElectoral();
        LinkedList<Votante> votantes = new LinkedList<>();
        int n;
        bW.write("Indique cuantos candidatos existen: ");
        bW.newLine();
        bW.flush();
        n = Integer.parseInt(bR.readLine());
        bW.newLine();
        bW.flush();
        for (int i = 0; i < n; i++) {
            bW.write("Indique el nombre del candidato " + (i + 1) + " :");
            bW.newLine();
            bW.flush();
            String nombre = bR.readLine();
            bW.write("Indique el ID del candidato " + (i + 1) + " :");
            bW.newLine();
            bW.flush();
            int idCandidato = Integer.parseInt(bR.readLine());
            bW.write("Indique partido del candidato " + (i + 1) + " :");
            bW.newLine();
            bW.flush();
            String partido = bR.readLine();

            Candidato candidato = new Candidato(idCandidato, nombre, partido); // ID = i + 1
            urna.agregarCandidato(candidato);
        }
        bW.write("Candidato/s agregados con exito");
        bW.newLine();
        bW.flush();

        bW.write("Indique cuántos votantes desea registrar: ");
        bW.newLine();
        bW.flush();
        int nVotantes = Integer.parseInt(bR.readLine());

        for (int i = 0; i < nVotantes; i++) {
            bW.write("Nombre del votante " + (i + 1) + ": ");
            bW.flush();
            String nombreVotante = bR.readLine();

            bW.write("ID del votante " + (i + 1) + " ingrese: ");
            bW.newLine();
            bW.flush();
            int idVotante = Integer.parseInt(bR.readLine());

            boolean idRepetido = false;
            for (Votante votanteExistente : votantes) {
                if (votanteExistente.getIdVotante() == idVotante) {
                    idRepetido = true;
                    break;
                }
            }
            if (idRepetido) {
                bW.write("Ese ID ya ha sido registrado. Intente con otro.");
                bW.newLine();
                bW.flush();
                i--;
                continue;
            }
            Votante v = new Votante(idVotante, nombreVotante, false); // ID 101, 102, etc.
            votantes.add(v);
        }
        bW.write("--- Ingreso de votos ---"); //con --- se ven bonitos
        bW.flush();
        for (Votante v : votantes) {
            if (v.getYaVoto()) {
                bW.write("El votante " + v.getNombre() + " ya ha votado y no puede votar de nuevo.");
                bW.newLine();
                bW.flush();
                continue;
            }

            bW.write("Votante: " + v.getNombre() + ", elija el ID del candidato: ");
            bW.newLine();
            bW.write("(ID disponibles):");
            bW.newLine();
            for (Candidato c : urna.getListaCandidatos()) {
                bW.write("ID: " + c.getIdCandidato() + " - " + c.getNombre() + " (" + c.getPartido() + ")");
                bW.newLine();
            }
            bW.flush();

            int idElegido = Integer.parseInt(bR.readLine());
            urna.registrarVoto(v, idElegido);
        }
        bW.write("--- Resultados finales ---");
        bW.write(urna.obtenerResultados());
        bW.newLine();
        bW.flush();
    }
}