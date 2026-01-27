package data;

import application.model.*;
import javafx.collections.FXCollections;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Utility class that produces sample collections of trading cards (Cromo).
 * <p>
 * This loader constructs a predefined set of teams and cards for demonstration
 * purposes. It is intentionally in-memory and synchronous; a progress callback
 * may be provided to report approximate load progress. The loader is
 * idempotent: repeated calls return the same collections once populated.
 */
public class DataLoader {

    /**
     * Utility class; prevent instantiation.
     */
    private DataLoader() {}

    /**
     * Shared collection for year 2023 created by the loader.
     * <p>
     * This static instance is populated the first time cargarColecciones is
     * invoked and then reused by subsequent calls.
     */
    private static Coleccion col2023 = new Coleccion(2023);
    // Add empty placeholder collections for 2024 and 2025 so UI can show "no cromos" if requested

    /**
     * Loads and returns the available collections.
     * <p>
     * Backward-compatible convenience overload that does not report progress.
     * Internally delegates to cargarColecciones(Consumer).
     *
     * @return an immutable list containing all known collections
     */
    public static List<Coleccion> cargarColecciones() {
        // backward-compatible alias: no progress reporting
        return cargarColecciones(null);
    }

    /**
     * Loads and returns the available collections, optionally reporting progress.
     * <p>
     * The progress consumer, if provided, will be called with values in the
     * range 0.0..1.0 as the method adds cromos. The method is idempotent and
     * will immediately report completion if the collection was already
     * populated.
     *
     * @param progress a {@code java.util.function.Consumer<Double>} that receives progress updates, or
     *                 null if progress reporting is not required
     * @return an immutable list containing all known collections
     */
    public static List<Coleccion> cargarColecciones(Consumer<Double> progress) {

        // If already populated, do nothing (idempotent)
        if (col2023 != null && col2023.contarCromos() > 0) {
            if (progress != null) progress.accept(1.0);
            // return all known collections, even if some are empty
            return List.of(col2023);
        }

        // Create some teams to assign to cromos
        Equipo rm = new Equipo("Madrid", "madrid.png");
        Equipo bar = new Equipo("Barcelona", "barcelona.png");
        Equipo atm = new Equipo("Atlético ", "atm.png");
        Equipo sev = new Equipo("Sevilla", "sevilla.png");
        Equipo bet = new Equipo("Betis", "betis.png");
        Equipo vil = new Equipo("Villarreal", "villarreal.png");
        Equipo ath = new Equipo("Athletic ", "athletic.png");
        Equipo val = new Equipo("Valencia", "valencia.png");
        Equipo rea = new Equipo("Sociedad", "real.png");
        Equipo cel = new Equipo("Celta ", "celta.png");

        List<Runnable> ops = new ArrayList<>();
        
        
        // Build the list of agregarCromo operations so we can report progress reliably
        //athletic
        ops.add(() -> col2023.agregarCromo(new Cromo("Ernesto", ath, TipoCarta.ENTRENADOR, 2023, 2.5, true, "ernesto.jpg", new Estadistica(26,0,0,7.0), "entrenador", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Unai Simón", ath, TipoCarta.NORMAL, 2023, 1.0, false, "unaisimon.jpg", new Estadistica(26,0,0,7.5), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Vivian ", ath, TipoCarta.NORMAL, 2023, 1.0, true, "vivian.jpg", new Estadistica(26,1,1,6.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Yeray", ath, TipoCarta.NORMAL, 2023, 1.0, false, "yeray.jpg", new Estadistica(26,2,2,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Muniain", ath, TipoCarta.NORMAL, 2023, 1.0, true, "muniain.jpg", new Estadistica(26,3,5,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Nico Williams", ath, TipoCarta.NORMAL, 2023, 1.0, false, "nico.jpg", new Estadistica(26,12,4,8.0), "delantero", false)));
        
        ops.add(() -> col2023.agregarCromo(new Cromo("Muniain", ath, TipoCarta.ESPECIAL, 2023, 5.0, true, "muniainesp.jpg", new Estadistica(26,6,10,8.5), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Blindados", ath, TipoCarta.ESPECIAL, 2023, 6.0, false, "blindadosatl.jpg", new Estadistica(26,0,0,8.4), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Imparables", ath, TipoCarta.ESPECIAL, 2023, 5.0, true, "williams.jpg", new Estadistica(26,8,12,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Ander", ath, TipoCarta.ESPECIAL, 2023, 5.0, true, "ander.jpg", new Estadistica(26,4,6,7.5), "defensa", false)));
        
        //atletico de madrid
        ops.add(() -> col2023.agregarCromo(new Cromo("Simeone", atm, TipoCarta.ENTRENADOR, 2023, 2.5, true, "simeone.jpg", new Estadistica(22,0,0,7.0), "entrenador", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Oblak", atm, TipoCarta.NORMAL, 2023, 1.0, false, "oblak.jpg", new Estadistica(22,0,0,8.0), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Giménez", atm, TipoCarta.NORMAL, 2023, 1.0, true, "gimenez.jpg", new Estadistica(22,1,2,6.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Savic", atm, TipoCarta.NORMAL, 2023, 1.0, false, "savic.jpg", new Estadistica(22,2,1,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Koke", atm, TipoCarta.NORMAL, 2023, 1.0, true, "koke.jpg", new Estadistica(22,3,5,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Griezmann", atm, TipoCarta.NORMAL, 2023, 1.0, false, "griezman.jpg", new Estadistica(22,10,7,8.0), "delantero", false)));
        
        ops.add(() -> col2023.agregarCromo(new Cromo("Koke", atm, TipoCarta.ESPECIAL, 2023, 5.0, true, "kokeesp.jpg", new Estadistica(22,5,10,8.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Imparablers", atm, TipoCarta.ESPECIAL, 2023, 6.0, false, "griezmanesp.jpg", new Estadistica(22,0,0,8.4), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Carrasco", atm, TipoCarta.ESPECIAL, 2023, 5.0, true, "carrasco.jpg", new Estadistica(22,8,12,8.0), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Blindados", atm, TipoCarta.ESPECIAL, 2023, 5.0, true, "blindadosatm.jpg", new Estadistica(22,4,6,7.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Nahuel Molina", atm, TipoCarta.ESPECIAL, 2023, 6.0, false, "nauel.jpg", new Estadistica(22,3,4,7.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Griezmann", atm, TipoCarta.BDO, 2023, 7.0, true, "grizmanbdo.jpg", new Estadistica(22,12,8,9.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Oblak", atm, TipoCarta.BDO, 2023, 8.0, false, "oblakbdo.jpg", new Estadistica(22,0,0,9.5), "portero", false)));
       
        // barcelona
        ops.add(() -> col2023.agregarCromo(new Cromo("Xavi", bar, TipoCarta.ENTRENADOR, 2023, 5.0, false, "xavi.jpg", new Estadistica(25,0,0,7.0), "entrenador", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Ter Stegen", bar, TipoCarta.NORMAL, 2023, 1.0, true, "terstegen.jpg", new Estadistica(25,0,0,7.5), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Araujo", bar, TipoCarta.NORMAL, 2023, 1.0, false, "araujo.jpg", new Estadistica(25,1,1,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Balde", bar, TipoCarta.NORMAL, 2023, 1.0, true, "balde.jpg", new Estadistica(25,2,2,6.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Gavi", bar, TipoCarta.NORMAL, 2023, 1.0, false, "gavi.jpg", new Estadistica(25,5,10,8.0), "medio" , false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Lewandowski", bar, TipoCarta.NORMAL, 2023, 1.0, true, "lewan.jpg", new Estadistica(25,20,5,9.0), "delantero", false)));

        ops.add(() -> col2023.agregarCromo(new Cromo("Raphinha", bar, TipoCarta.ESPECIAL, 2023, 5.0, true, "raphinha.jpg", new Estadistica(25,8,12,8.5), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Ter Stegen", bar, TipoCarta.ESPECIAL, 2023, 6.0, false, "terstegenesp.jpg", new Estadistica(21,0,0,7.4), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Imparables", bar, TipoCarta.ESPECIAL, 2023, 7.0, true, "barcatrio.jpg", new Estadistica(25,6,15,8.8), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Eric", bar, TipoCarta.ESPECIAL, 2023, 5.0, true, "eric.jpg", new Estadistica(25,10,10,8.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Bellerín", bar, TipoCarta.ESPECIAL, 2023, 6.0, false, "bellerin.jpg", new Estadistica(25,5,20,8.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Balde", bar, TipoCarta.ESPECIAL, 2023, 7.0, true, "baldeesp.jpg", new Estadistica(25,10,15,9.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Kessie", bar, TipoCarta.ESPECIAL, 2023, 25.0, true, "kessie.jpg", new Estadistica(25,30,10,9.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Lewandowski", bar, TipoCarta.BDO, 2023, 30.0, false, "lewanbdo.jpg", new Estadistica(25,25,15,9.8), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Pedri", bar, TipoCarta.BDO, 2023, 25.0, true, "pedri.jpg", new Estadistica(25,20,20,9.0), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Dembélé", bar, TipoCarta.BDO, 2023, 28.0, true, "dembelebdo.jpg", new Estadistica(25,22,18,9.2), "delantero", false)));

        // betis
        ops.add(() -> col2023.agregarCromo(new Cromo("Pellegrini", bet, TipoCarta.ENTRENADOR, 2023, 2.5, true, "manuel.jpg", new Estadistica(24,0,0,7.0), "entrenador", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Bravo", bet, TipoCarta.NORMAL, 2023, 1.0, false, "bravo.jpg", new Estadistica(24,0,0,7.5), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Pezzela", bet, TipoCarta.NORMAL, 2023, 1.0, true, "pezzela.jpg", new Estadistica(24,1,1,6.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Edgar", bet, TipoCarta.NORMAL, 2023, 1.0, false, "edgar.jpg", new Estadistica(24,2,2,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Joaquin", bet, TipoCarta.NORMAL, 2023, 1.0, true, "joaquin.jpg", new Estadistica(24,3,5,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Juanmi", bet, TipoCarta.NORMAL, 2023, 1.0, false, "juanmi.jpg", new Estadistica(24,12,4,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Borja Iglesias", bet, TipoCarta.ESPECIAL, 2023, 5.0, true, "borja.jpg", new Estadistica(24,6,10,8.5), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Blindados", bet, TipoCarta.ESPECIAL, 2023, 6.0, false, "porteros.jpg", new Estadistica(24,0,0,8.4), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Luiz Henrique", bet, TipoCarta.ESPECIAL, 2023, 5.0, true, "luiz.jpg", new Estadistica(24,8,12,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("LuizFelipe", bet, TipoCarta.ESPECIAL, 2023, 5.0, true, "luizfelipe.jpg", new Estadistica(24,4,6,7.5), "defensa", false)));

        //celta
        ops.add(() -> col2023.agregarCromo(new Cromo("Carlos", cel, TipoCarta.ENTRENADOR, 2023, 2.5, true, "carlos.jpg", new Estadistica(21,0,0,7.0), "entrenador", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Ivan Villar", cel, TipoCarta.NORMAL, 2023, 1.0, false, "ivanvillar.jpg", new Estadistica(21,0,0,7.5), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Aidoo", cel, TipoCarta.NORMAL, 2023, 1.0, true, "aidoo.jpg", new Estadistica(21,1,1,6.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Nuñez", cel, TipoCarta.NORMAL, 2023, 1.0, false, "nunyez.jpg", new Estadistica(21,2,2,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Cervi", cel, TipoCarta.NORMAL, 2023, 1.0, true, "cervi.jpg", new Estadistica(21,3,5,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Larsen", cel, TipoCarta.NORMAL, 2023, 1.0, false, "larsen.jpg", new Estadistica(21,15,7,8.0), "delantero", false)));
        
        ops.add(() -> col2023.agregarCromo(new Cromo("Iago Aspas", cel, TipoCarta.ESPECIAL, 2023, 5.0, true, "iagoesp.jpg", new Estadistica(21,10,10,8.5), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Gabri Veiga", cel, TipoCarta.ESPECIAL, 2023, 6.0, false, "gabri.jpg", new Estadistica(21,0,0,8.4), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Marchesín", cel, TipoCarta.ESPECIAL, 2023, 5.0, true, "marchesin.jpg", new Estadistica(21,5,12,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Larsen", cel, TipoCarta.ESPECIAL, 2023, 5.0, true, "larsen.jpg", new Estadistica(21,4,6,7.5), "defensa", false)));
        
        // real Madrid
        ops.add(() -> col2023.agregarCromo(new Cromo("Ancelotti", rm, TipoCarta.ENTRENADOR, 2023, 2.5, true, "ancelotti.jpg", new Estadistica(20,0,0,0.0), "entrenador", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Courtois", rm, TipoCarta.NORMAL, 2023, 1.0, false, "courtois.jpg", new Estadistica(20,0,0,7.0), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Carvajal", rm, TipoCarta.NORMAL, 2023, 1.0, true, "carvajal.jpg", new Estadistica(20,2,3,6.5), "defensa", true)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Rudiger", rm, TipoCarta.NORMAL, 2023, 1.0, false, "rudiger.jpg", new Estadistica(20,1,1,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Toni Kross", rm, TipoCarta.NORMAL, 2023, 1.0, true, "kross.jpg", new Estadistica(20,3,8,7.5), "medio", true)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Benzema", rm, TipoCarta.NORMAL, 2023, 1.0, false, "benzema.jpg", new Estadistica(18,15,7,8.0), "delantero", false)));

        ops.add(() -> col2023.agregarCromo(new Cromo("Rudiger", rm, TipoCarta.ESPECIAL, 2023, 5.0, true, "rudigeresp.jpg", new Estadistica(20,4,10,8.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Blindados", rm, TipoCarta.ESPECIAL, 2023, 5.0, true, "chuameni.jpg", new Estadistica(20,2,5,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Camavinga", rm, TipoCarta.ESPECIAL, 2023, 6.0, true, "camavinga.jpg", new Estadistica(20,5,10,8.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Asensio", rm, TipoCarta.ESPECIAL, 2023, 5.0, true, "asensio.jpg", new Estadistica(20,4,2,6.0), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Rodrigo", rm, TipoCarta.ESPECIAL, 2023, 5.0, true, "rodrigo.jpg", new Estadistica(20,4,10,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Imparables", rm, TipoCarta.ESPECIAL, 2023, 7.0, true, "modridesp.jpg", new Estadistica(20,5,10,8.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Vinicius", rm, TipoCarta.BDO, 2023, 20.0, true, "vini.jpg", new Estadistica(20,10,5,7.5), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Benzema", rm, TipoCarta.BDO, 2023, 20.0, false, "bemzemabdo.jpg", new Estadistica(20,2,10,8.0), "delantero", false)));

        

        // sevilla
        ops.add(() -> col2023.agregarCromo(new Cromo("Sampaoli", sev, TipoCarta.ENTRENADOR, 2023, 2.5, true, "sampaoli.jpg", new Estadistica(23,0,0,7.0), "entrenador" , false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Bounou", sev, TipoCarta.NORMAL, 2023, 1.0, false, "bounou.jpg", new Estadistica(23,0,0,7.5), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Jesús Navas", sev, TipoCarta.NORMAL, 2023, 1.0, true, "jesusnavas.jpg", new Estadistica(23,1,1,6.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Montiel", sev, TipoCarta.NORMAL, 2023, 1.0, false, "montiel.jpg", new Estadistica(23,2,2,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Isco", sev, TipoCarta.NORMAL, 2023, 1.0, true, "isco.jpg", new Estadistica(23,3,4,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("En-Nesyri", sev, TipoCarta.NORMAL, 2023, 1.0, false, "ennesiry.jpg", new Estadistica(23,15,5,8.0), "delantero", false)));

        ops.add(() -> col2023.agregarCromo(new Cromo("Papu Gómez", sev, TipoCarta.ESPECIAL, 2023, 5.0, false, "papu.jpg", new Estadistica(23,10,8,8.5), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Bounou", sev, TipoCarta.ESPECIAL, 2023, 6.0, true, "bounouesp.jpg", new Estadistica(23,0,0,8.4), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Nianzou", sev, TipoCarta.ESPECIAL, 2023, 5.0, true, "nianzou.jpg", new Estadistica(23,5,10,8.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Carmona", sev, TipoCarta.ESPECIAL, 2023, 5.0, false, "carmona.jpg", new Estadistica(23,4,6,7.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Januzaj", sev, TipoCarta.ESPECIAL, 2023, 6.0, true, "januzaj.jpg", new Estadistica(23,6,12,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Marcao", sev, TipoCarta.ESPECIAL, 2023, 7.0, false, "marcao.jpg", new Estadistica(23,20,10,9.0), "defensa", false)));
        
        // sociedad
        
        ops.add(() -> col2023.agregarCromo(new Cromo("Imanol", rea, TipoCarta.ENTRENADOR, 2023, 2.5, true, "imanol.jpg", new Estadistica(19,0,0,7.0), "entrenador", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Remiro", rea, TipoCarta.NORMAL, 2023, 1.0, false, "remiro.jpg", new Estadistica(19,0,0,7.5), "portero", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Gorosabel", rea, TipoCarta.NORMAL, 2023, 1.0, true, "gorosabel.jpg", new Estadistica(19,1,1,6.5), "defensa", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Le Normand", rea, TipoCarta.NORMAL, 2023, 1.0, false, "lenormand.jpg", new Estadistica(19,2,2,6.0), "defensa", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Oyarzabal", rea, TipoCarta.NORMAL, 2023, 1.0, true, "oyarzabal.jpg", new Estadistica(19,3,5,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Sorloth", rea, TipoCarta.NORMAL, 2023, 1.0, false, "sorloth.jpg", new Estadistica(19,12,4,8.0), "delantero", false)));
		
        ops.add(() -> col2023.agregarCromo(new Cromo("Mikel Merino", rea, TipoCarta.ESPECIAL, 2023, 5.0, true, "merino.jpg", new Estadistica(19,6,10,8.5), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Kubo", rea, TipoCarta.ESPECIAL, 2023, 6.0, false, "kubo.jpg", new Estadistica(19,0,0,8.4), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Sadiq", rea, TipoCarta.ESPECIAL, 2023, 5.0, true, "sadiq.jpg", new Estadistica(19,8,12,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Cho", rea, TipoCarta.ESPECIAL, 2023, 5.0, true, "cho.jpg", new Estadistica(19,4,6,7.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Remiro", rea, TipoCarta.ESPECIAL, 2023, 6.0, false, "remiroesp.jpg", new Estadistica(19,3,4,7.0), "defensa", false)));
       
        //valencia
        ops.add(() -> col2023.agregarCromo(new Cromo("Baraja", val, TipoCarta.ENTRENADOR, 2023, 2.5, true, "baraja.jpg", new Estadistica(18,0,0,7.0), "entrenador", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Mamardashvili", val, TipoCarta.NORMAL, 2023, 1.0, false, "mamardashvili.jpg", new Estadistica(18,0,0,7.5), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Gabriel", val, TipoCarta.NORMAL, 2023, 1.0, true, "gabriel.jpg", new Estadistica(18,1,1,6.5), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Gaya", val, TipoCarta.NORMAL, 2023, 1.0, false, "gaya.jpg", new Estadistica(18,2,2,6.0), "defensa", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Ilaix", val, TipoCarta.NORMAL, 2023, 1.0, true, "ilaix.jpg", new Estadistica(18,3,5,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Cavani", val, TipoCarta.NORMAL, 2023, 1.0, false, "cavani.jpg", new Estadistica(18,12,4,8.0), "delantero", false)));
        
        ops.add(() -> col2023.agregarCromo(new Cromo("Mamardashvili", val, TipoCarta.ESPECIAL, 2023, 5.0, true, "mamardashviliesp.jpg", new Estadistica(18,6,10,8.5), "portero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Nico", val, TipoCarta.ESPECIAL, 2023, 6.0, false, "nico.jpg", new Estadistica(18,0,0,8.4), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Samu Castillejo", val, TipoCarta.ESPECIAL, 2023, 5.0, true, "samucastillejo.jpg", new Estadistica(18,8,12,8.0), "delantero", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Hugo Guillamón", val, TipoCarta.ESPECIAL, 2023, 5.0, true, "guillamon.jpg", new Estadistica(18,4,6,7.5), "medio", false)));
        ops.add(() -> col2023.agregarCromo(new Cromo("Imparables", val, TipoCarta.ESPECIAL, 2023, 6.0, false, "triovalencia.jpg", new Estadistica(18,3,4,7.0), "delantero", false)));
        //villareal
        ops.add(() -> col2023.agregarCromo(new Cromo("Quique Setién", vil, TipoCarta.ENTRENADOR, 2023, 2.5, true, "setien.jpg", new Estadistica(17,0,0,7.0), "entrenador", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Rulli", vil, TipoCarta.NORMAL, 2023, 1.0, false, "rulli.jpg", new Estadistica(17,0,0,7.5), "portero", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Albiol", vil, TipoCarta.NORMAL, 2023, 1.0, true, "albiol.jpg", new Estadistica(17,1,1,6.5), "defensa", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Foyth", vil, TipoCarta.NORMAL, 2023, 1.0, false, "foyth.jpg", new Estadistica(17,2,2,6.0), "defensa", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Parejo", vil, TipoCarta.NORMAL, 2023, 1.0, true, "parejo.jpg", new Estadistica(17,3,5,7.5), "medio", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Gerard Moreno", vil, TipoCarta.NORMAL, 2023, 1.0, false, "gerard.jpg", new Estadistica(17,12,4,8.0), "delantero", false)));
		
		ops.add(() -> col2023.agregarCromo(new Cromo("Jackson", vil, TipoCarta.ESPECIAL, 2023, 5.0, true, "jackson.jpg", new Estadistica(17,6,10,8.5), "delantero", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Blindados", vil, TipoCarta.ESPECIAL, 2023, 6.0, false, "blindadovilla.jpg", new Estadistica(17,0,0,8.4), "defensa", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Alex Baena", vil, TipoCarta.ESPECIAL, 2023, 5.0, true, "alexbaena.jpg", new Estadistica(17,8,12,8.0), "delantero", false)));
		ops.add(() -> col2023.agregarCromo(new Cromo("Morales", vil, TipoCarta.ESPECIAL, 2023, 5.0, true, "morales.jpg", new Estadistica(17,4,6,7.5), "defensa", false)));
		// You can add more ops or leave commented ones out
        int total = ops.size();
        for (int i = 0; i < total; i++) {
            try {
                ops.get(i).run();
            } catch (Exception ignored) {}
            if (progress != null) {
                double p = (i + 1) / (double) total;
                try { progress.accept(p); } catch (Exception ignored) {}
            }
            // removed artificial sleep to speed up loading
         }

         if (progress != null) progress.accept(1.0);
         // return all known collections so UI can report availability
         return List.of(col2023);
     }
     /**
      * Returns the collections currently known to the loader.
      * <p>
      * This method returns an immutable list containing the in-memory
      * collection instances. Useful for callers that only need read access
      * and do not want to trigger a load operation.
      *
      * @return an immutable list with the known collections
      */
     public static List<Coleccion> getColecciones() {
         return List.of(col2023);
     }
 }