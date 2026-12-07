package core;

import java.util.HashMap;
import java.util.Map;

public final class I18n {

    private static final Map<String, String[]> T = new HashMap<>();
    private static boolean english;

    private I18n() { }

    private static void p(String key, String es, String en) { T.put(key, new String[]{es, en}); }

    static {
        p("login", "INICIAR SESION", "LOG IN");
        p("register", "CREAR CUENTA", "SIGN UP");
        p("createPlayer", "CREAR PLAYER", "CREATE PLAYER");
        p("user", "USUARIO:", "USERNAME:");
        p("fullName", "NOMBRE COMPLETO:", "FULL NAME:");
        p("password", "CONTRASEÑA:", "PASSWORD:");
        p("confirm", "CONFIRMAR CONTRASEÑA:", "CONFIRM PASSWORD:");
        p("showPass", "VER CONTRASEÑA", "SHOW PASSWORD");
        p("hidePass", "OCULTAR CONTRASEÑA", "HIDE PASSWORD");
        p("exit", "SALIR", "EXIT");
        p("back", "VOLVER", "BACK");
        p("err.empty", "Llena todos los campos.", "Fill in every field.");
        p("err.noUser", "Ese usuario no existe.", "That user does not exist.");
        p("err.wrongPass", "Contraseña incorrecta.", "Wrong password.");
        p("err.corrupt", "El perfil esta dañado.", "The profile file is damaged.");
        p("err.userExists", "Ese usuario ya existe.", "That username is taken.");
        p("err.badUser", "Usuario: 3-16 letras/numeros, sin espacios.", "Username: 3-16 letters/digits, no spaces.");
        p("err.weak", "La contraseña no cumple los requisitos.", "Password does not meet the rules.");
        p("err.mismatch", "Las contraseñas no coinciden.", "Passwords do not match.");
        p("err.io", "No se pudo guardar. Intenta de nuevo.", "Could not save. Try again.");
        p("ok.registered", "¡Cuenta creada! Ya puedes iniciar sesion.", "Account created! You can log in now.");
        p("req.len", "8 caracteres minimo", "At least 8 characters");
        p("req.upper", "Una mayuscula", "One uppercase letter");
        p("req.lower", "Una minuscula", "One lowercase letter");
        p("req.digit", "Un numero", "One number");
        p("req.symbol", "Un simbolo", "One symbol");
        p("req.match", "Las contraseñas coinciden", "Passwords match");
        p("menu", "MENU", "MENU");
        p("shifts", "TURNOS NOCTURNOS", "NIGHT SHIFTS");
        p("you", "TÚ", "YOU");
        p("play", "JUGAR", "PLAY");
        p("settings", "CONFIGURACION", "SETTINGS");
        p("stats", "ESTADISTICAS", "STATISTICS");
        p("logout", "CERRAR SESION", "LOG OUT");
        p("welcome", "BIENVENIDO,", "WELCOME,");
        p("generalScore", "PUNTAJE GENERAL", "GENERAL SCORE");
        p("lang", "IDIOMA: ES", "LANGUAGE: EN");
        p("comingSoon", "PROXIMAMENTE", "COMING SOON");
        p("comingSoonText", "Esta seccion se completara en la siguiente entrega.", "This section will be finished in the next delivery.");
        p("newGame", "NUEVA PARTIDA", "NEW GAME");
        p("continue", "CONTINUAR PARTIDA", "CONTINUE GAME");
        p("deleteGame", "ELIMINAR PARTIDA", "DELETE GAME");
        p("slot", "PARTIDA", "SAVE");
        p("empty", "- VACIO -", "- EMPTY -");
        p("pickSlotNew", "ELIGE UN ESPACIO LIBRE", "PICK A FREE SLOT");
        p("pickSlotContinue", "ELIGE UNA PARTIDA", "PICK A SAVE");
        p("pickSlotDelete", "¿CUAL PARTIDA ELIMINAR?", "WHICH SAVE TO DELETE?");
        p("slotsFull", "Los 3 espacios estan ocupados. ¿Eliminar una partida?", "All 3 slots are used. Delete a save?");
        p("noSaves", "No tienes partidas guardadas.", "You have no saved games.");
        p("confirmDelete", "¿Seguro que deseas eliminar la partida %d? No se puede deshacer.", "Delete save %d? This cannot be undone.");
        p("deleted", "Partida eliminada", "Save deleted");
        p("yes", "SI", "YES");
        p("no", "NO", "NO");
        p("ok", "OK", "OK");
        p("cancel", "CANCELAR", "CANCEL");
        p("created", "Creada", "Created");
        p("night", "NOCHE", "NIGHT");
        p("pts", "PTS", "PTS");
        p("time", "TIEMPO", "TIME");
        p("map", "MAPA DE NOCHES", "NIGHTS MAP");
        p("locked", "BLOQUEADO", "LOCKED");
        p("available", "DISPONIBLE", "AVAILABLE");
        p("completedLbl", "COMPLETADO", "COMPLETED");
        p("start", "COMENZAR", "START");
        p("close", "CERRAR", "CLOSE");
        p("unlocked", "¡Noche %d desbloqueada!", "Night %d unlocked!");
        p("record", "¡Nuevo record! %d pts", "New record! %d pts");
        p("saved", "Partida guardada", "Game saved");
        p("level", "NIVEL", "LEVEL");
        p("rule.noTime", "No tiene tiempo limite", "No time limit");
        p("rule.time", "Tiene %s min de tiempo limite", "%s min time limit");
        p("rule.hintsInf", "Se puede pedir pista", "You can ask for clues");
        p("rule.hints", "Se puede pedir %d pistas", "You can ask for %d clues");
        p("rule.hint1", "Se puede pedir 1 pista", "You can ask for 1 clue");
        p("rule.failsInf", "Se puede fallar varias veces", "You can fail many times");
        p("rule.fails", "Se puede fallar %d", "You can fail %d times");
        p("rule.fails0", "No se puede fallar", "No mistakes allowed");
        p("best", "MEJOR", "BEST");
        p("moves", "MOV", "MOVES");
        p("fails", "FALLOS", "FAILS");
        p("filled", "LLENO", "FILLED");
        p("paused", "PAUSA", "PAUSED");
        p("resume", "REANUDAR", "RESUME");
        p("restart", "REINICIAR NIVEL", "RESTART LEVEL");
        p("undo", "DESHACER", "UNDO");
        p("saveExit", "GUARDAR Y SALIR DEL NIVEL", "SAVE & EXIT LEVEL");
        p("music", "MUSICA", "MUSIC");
        p("sfx", "EFECTOS", "SFX");
        p("mute", "SILENCIO", "MUTE");
        p("askPuppet", "¿Necesitas ayuda? Tocame (%s)", "Need help? Tap me (%s)");
        p("puppetGive", "Dejame guiarte. ¡Esta conexion es tuya!", "Let me guide you. This connection is yours!");
        p("puppetLook", "Mira bien... veo lo que te falto.", "Look closer... I see what you missed.");
        p("puppetNone", "No hay pistas esta noche...", "No clues tonight...");
        p("puppetDone", "Ya no tengo mas pistas para ti.", "I have no more clues for you.");
        p("fillAll", "¡Llena todo el tablero!", "Fill the whole board!");
        p("summary", "TIEMPO %s   FALLOS %d   PTS %d", "TIME %s   FAILS %d   PTS %d");
        p("toMap", "MAPA", "MAP");
        p("retry", "REINTENTAR", "RETRY");
        p("gameWon", "¡JUEGO COMPLETADO! Sobreviviste las 5 noches.", "GAME COMPLETE! You survived all 5 nights.");
        p("undoEmpty", "Nada que deshacer", "Nothing to undo");
        p("tab.data", "DATOS", "PROFILE");
        p("tab.avatar", "AVATAR", "AVATAR");
        p("tab.audio", "AUDIO", "AUDIO");
        p("tab.lang", "IDIOMA", "LANGUAGE");
        p("registeredAt", "ACTIVO DESDE:", "ACTIVE SINCE:");
        p("lastSession", "ULTIMA SESION:", "LAST SESSION:");
        p("firstSession", "Primera vez", "First time");
        p("saveName", "GUARDAR NOMBRE", "SAVE NAME");
        p("nameSaved", "Nombre actualizado", "Name updated");
        p("nickname", "APODO (UNICO):", "NICKNAME (UNIQUE):");
        p("saveNick", "GUARDAR", "SAVE");
        p("nickSaved", "Apodo actualizado", "Nickname updated");
        p("err.nickTaken", "Ese apodo ya lo usa otro jugador", "That nickname is already taken");
        p("err.badNick", "El apodo debe tener de 3 a 16 letras o numeros, sin espacios", "Nickname must be 3-16 letters or numbers, no spaces");
        p("changePass", "CAMBIAR CONTRASEÑA", "CHANGE PASSWORD");
        p("currentPass", "CONTRASEÑA ACTUAL:", "CURRENT PASSWORD:");
        p("newPass", "NUEVA CONTRASEÑA:", "NEW PASSWORD:");
        p("passChanged", "Contraseña cambiada", "Password changed");
        p("err.wrongCurrent", "La contraseña actual es incorrecta.", "The current password is wrong.");
        p("deleteAccount", "ELIMINAR CUENTA", "DELETE ACCOUNT");
        p("confirmDeleteAcc", "¿Eliminar tu cuenta? Se borraran tu perfil, partidas y estadisticas.", "Delete your account? Your profile, saves and stats will be erased.");
        p("confirmDeleteAcc2", "Ultima confirmacion: esto NO se puede deshacer. ¿Continuar?", "Last confirmation: this CANNOT be undone. Continue?");
        p("accountDeleted", "Cuenta eliminada", "Account deleted");
        p("pickAvatar", "ELIGE TU AVATAR", "PICK YOUR AVATAR");
        p("preview", "VISTA PREVIA", "PREVIEW");
        p("confirmAvatar", "CONFIRMAR AVATAR", "CONFIRM AVATAR");
        p("avatarSaved", "Avatar guardado", "Avatar saved");
        p("tracks", "PISTAS (MENU / MAPA / ESCUCHAR)", "TRACKS (MENU / MAP / LISTEN)");
        p("menuShort", "MENU", "MENU");
        p("mapShort", "MAPA", "MAP");
        p("musicOn", "MUSICA ACTIVADA", "MUSIC ON");
        p("musicOff", "MUSICA DESACTIVADA", "MUSIC OFF");
        p("track.menu", "Fazbear Theme", "Fazbear Theme");
        p("track.map", "Pizzeria Nocturna", "Night Pizzeria");
        p("track.pizzeria", "Pizzeria", "Pizzeria");
        p("track.showtime", "Showtime", "Showtime");
        p("track.carousel", "Carrusel", "Carousel");
        p("track.lullaby", "Cancion de Cuna", "Lullaby");
        p("pickLang", "ELIGE EL IDIOMA", "PICK THE LANGUAGE");
        p("langSaved", "Idioma guardado", "Language saved");
        p("tab.mine", "MIS DATOS", "MY STATS");
        p("tab.history", "HISTORIAL", "HISTORY");
        p("tab.ranking", "RANKING", "RANKING");
        p("st.games", "Partidas jugadas", "Games played");
        p("st.attempts", "Niveles jugados", "Levels played");
        p("st.completed", "Niveles completados", "Levels completed");
        p("st.avg", "Tiempo promedio por nivel", "Average time per level");
        p("st.total", "Tiempo total jugado", "Total time played");
        p("st.score", "Puntaje general", "General score");
        p("st.wins", "Victorias / derrotas", "Wins / losses");
        p("noHistory", "Todavia no has jugado ninguna noche.", "You have not played any night yet.");
        p("res.WIN", "GANO", "WON");
        p("res.TIME_UP", "TIEMPO", "TIME UP");
        p("res.SHIFT_FAILED", "PERDIO", "LOST");
        p("res.QUIT", "SALIO", "QUIT");
        p("res.RESTART", "REINICIO", "RESTART");
        p("date", "FECHA", "DATE");
        p("result", "RESULTADO", "RESULT");
        p("rankTitle", "MEJORES JUGADORES", "TOP PLAYERS");
        p("yourPos", "Tu posicion: #%d de %d", "Your position: #%d of %d");
        p("noPlayers", "No hay jugadores registrados.", "No registered players.");
        p("pay", "PAY TO THE ORDER OF:", "PAY TO THE ORDER OF:");
        p("chkScore", "Puntaje: %d", "Score: %d");
        p("loading", "CARGANDO", "LOADING");
        p("chainInfo", "Version especial: algunos puntos vienen encadenados", "Special version: some dots come chained");
        p("track.bite", "Join Us For A Bite", "Join Us For A Bite");
        p("track.alone", "Never Be Alone", "Never Be Alone");
        p("track.sleep", "Talking In Your Sleep", "Talking In Your Sleep");
        p("track.solong", "It's Been So Long", "It's Been So Long");
        p("track.fnafsong", "FNAF 1 Song", "FNAF 1 Song");
        p("trackLocked", "BLOQUEADA - gana la noche %d", "LOCKED - win night %d");
    }

    public static void setLanguage(String code) { english = "en".equalsIgnoreCase(code); }

    public static String language() { return english ? "en" : "es"; }

    public static boolean isEnglish() { return english; }

    public static String t(String key) {
        String[] v = T.get(key);
        if (v == null) return key;
        return english ? v[1] : v[0];
    }

    public static String f(String key, Object... args) { return String.format(t(key), args); }
}
