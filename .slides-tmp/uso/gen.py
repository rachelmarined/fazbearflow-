import json, os, html
ROOT = os.path.dirname(os.path.abspath(__file__))
E = html.escape

C = [
 ("herencia", "Herencia y abstracción",
  "Una clase padre tiene lo que todas comparten y las hijas lo heredan. Si es abstracta, es solo un molde: no se crea con new, solo sus hijas.",
  "Moldes para no repetir código",
  [("El juego", "AbstractPuzzleGame dice los pasos (iniciar, actualizar, dibujar, ganar) y FlowGame los hace a la manera de Flow Free."),
   ("Las noches", "BaseLevel es el molde y las 5 noches lo llenan: cada una con su tamaño, tiempo, pistas y errores."),
   ("Las pantallas", "BaseScreen hace lo común (mostrar, ocultar, liberar) y las 9 pantallas solo ponen lo suyo."),
   ("El tablero", "GameElement es todo lo que se dibuja en el tablero: fondo, tubo, pared, pista y cabeza del animatrónico.")]),
 ("polimorfismo", "Polimorfismo",
  "Tratar objetos de clases distintas como si fueran de su clase padre. Les hago la misma llamada y cada uno responde a su manera.",
  "Dibujar el tablero",
  [("Una sola lista", "Meto fondos, tubos, paredes, pistas y cabezas en una lista de tipo GameElement."),
   ("Una sola llamada", "A todos les digo draw() y cada uno se dibuja diferente. No pregunto qué clase es cada uno."),
   ("También en noches", "LevelFactory me da un BaseLevel y el juego no sabe ni le importa qué noche es."),
   ("También en pantallas", "El navegador cambia a cualquier BaseScreen, sea Login, Mapa o Juego.")]),
 ("recursividad", "Recursividad",
  "Un método que se llama a sí mismo con un problema más pequeño, hasta llegar a una condición de parada.",
  "Carpetas y caminos",
  [("Borrar una cuenta", "deleteRecursive borra la carpeta del usuario con todo lo de adentro. Para cuando ya no hay nada que borrar."),
   ("¿Están conectados?", "dfs sigue el tubo celda por celda para ver si una pareja de animatrónicos está unida. Para al llegar al otro extremo."),
   ("Dar pistas", "FlowSolver resuelve el nivel probando caminos y deshaciendo los que fallan (backtracking). Con esa solución doy las pistas."),
   ("Ranking y tamaño", "collectProfiles busca todos los perfiles y folderSize suma lo que pesa una carpeta.")]),
 ("pilas", "Pilas",
  "El último que entra es el primero que sale, como una pila de platos. La hice yo: LinkedStack, con nodos.",
  "Regresar y deshacer",
  [("Navegar pantallas", "Cada pantalla que abro se apila. Al presionar regresar, se saca la de arriba y vuelvo a la anterior."),
   ("Deshacer jugadas", "Cada trazo que suelto guarda una copia del tablero. Deshacer saca la última y el tablero vuelve atrás."),
   ("Límite de 60", "Si hay más de 60 jugadas guardadas, se borra la más vieja para no gastar memoria.")]),
 ("colas", "Colas",
  "El primero que entra es el primero que sale, como una fila del banco. Las hice yo: LinkedQueue y SyncQueue.",
  "Atender las cosas en orden",
  [("Jugadas", "Cada toque, arrastre o soltar del jugador se mete a la cola, y el hilo de lógica los atiende en orden."),
   ("Sonidos", "Cuando el juego pide un sonido, se mete a la cola y el hilo de audio los toca uno por uno."),
   ("Mensajes", "Los avisos de arriba de la pantalla salen uno por uno, 2.4 segundos cada uno, sin taparse."),
   ("Cola segura", "SyncQueue usa synchronized para que dos hilos la usen al mismo tiempo sin dañarla.")]),
 ("hilos", "Hilos",
  "Tareas que corren al mismo tiempo. Así el hilo principal solo dibuja y la pantalla nunca se congela.",
  "Cada hilo tiene un trabajo",
  [("Temporizador", "TimerThread cuenta el tiempo de la noche, avisa cada segundo y se pausa con el menú de pausa."),
   ("Audio", "El hilo de AudioManager reproduce sonidos y cambia la música sin trabar el juego."),
   ("Lógica", "LogicThread procesa lo que hace el jugador: conectar, cortar, deshacer y pedir pistas."),
   ("Autoguardado", "AutoSaveThread guarda cada 20 segundos si hubo cambios, y una vez más al cerrar.")]),
 ("binarios", "Archivos binarios",
  "Guardar objetos completos como bytes en archivos .dat. Las clases que se guardan tienen implements Serializable.",
  "Que nada se pierda",
  [("Qué guardo", "Cada usuario tiene su perfil, preferencias, estadísticas y hasta 3 partidas, cada uno en su .dat."),
   ("Guardar y leer", "write usa ObjectOutputStream y read usa ObjectInputStream. Guardo el objeto entero de una vez."),
   ("Al cerrar", "Al cerrar sesión o la ventana se guarda todo, y al entrar otra vez se lee desde los .dat."),
   ("Si se daña", "Si un archivo no existe o está dañado, read devuelve null y el juego no se cae: avisa o crea uno nuevo.")]),
]

SUM = [("Herencia", "Moldes: el juego, las 5 noches, las 9 pantallas y lo que se dibuja"),
       ("Polimorfismo", "Una lista de GameElement: a todos les digo draw() y cada uno se dibuja a su manera"),
       ("Recursividad", "Borrar la carpeta de un usuario y revisar si una pareja está conectada"),
       ("Pilas", "Regresar a la pantalla anterior y deshacer la última jugada"),
       ("Colas", "Jugadas, sonidos y mensajes, atendidos en el orden en que llegan"),
       ("Hilos", "Reloj, audio, lógica y autoguardado, para que la pantalla no se congele"),
       ("Binarios", "Perfil, preferencias, estadísticas y partidas en .dat, aunque cierres el juego")]

os.makedirs(os.path.join(ROOT, "project", "slides"), exist_ok=True)
def w(p, s):
    with open(os.path.join(ROOT, p), "w", encoding="utf-8", newline="\n") as f: f.write(s)

order = ["resumen"] + [c[0] for c in C]
deck = {"v": 5, "createdOnFiles": {"v": 1, "at": "2026-12-07T11:54:55Z"}, "lists": "css",
        "format": {"v": 1, "shared": ["project/deck.css"]}, "title": "En qué lo uso — Fazbear Flow",
        "size": "4:3", "order": order,
        "sections": {"s1": {"description": "Todo en una pantalla", "start": "resumen"},
                     "s2": {"description": "Cada concepto: qué es y en qué lo uso", "start": "herencia"}},
        "cover": "resumen",
        "faces": {"space-grotesk": {"family": "Space Grotesk", "href": "https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400..700&display=swap"},
                  "inter": {"family": "Inter", "href": "https://fonts.googleapis.com/css2?family=Inter:wght@400;600&display=swap"}},
        "designSystems": []}
w("project/deck.json", json.dumps(deck, ensure_ascii=False, indent=1))

rows = "\n".join(f'<div class="row"><p class="k">{E(k)}</p><p class="v">{E(v)}</p></div>' for k, v in SUM)
w("project/slides/resumen.html", f'''<section id="resumen" class="sum">
<p class="eyebrow">Fazbear Flow · en qué lo uso</p>
<h1>Todo en una pantalla</h1>
<div class="table">
{rows}
</div>
</section>''')

for i, (sid, name, que, lead, items) in enumerate(C, 1):
    its = "\n".join(f'<div class="item"><p class="it">{E(t)}</p><p class="id">{E(d)}</p></div>' for t, d in items)
    w(f"project/slides/{sid}.html", f'''<section id="{sid}" class="concept">
<p class="eyebrow">{i} de 7</p>
<h2>{E(name)}</h2>
<div class="que"><p class="ql">Qué es</p><p class="qt">{E(que)}</p></div>
<p class="lead">En qué lo uso: {E(lead.lower() if False else lead)}</p>
<div class="items">
{its}
</div>
</section>''')

w("project/deck.css", r""":root { --bg:#16101E; --panel:#241A31; --ink:#F4EFF9; --body:#D6CDE2; --gold:#F2C14E; --violet:#B9A2F7; }
section { padding: 88px 96px; background: var(--bg); color: var(--ink); font-family: 'Inter', Arial, sans-serif; }
section .eyebrow { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 26px; font-weight: 600; letter-spacing: .12em; text-transform: uppercase; color: var(--gold); margin: 0; }
.sum h1 { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 64px; font-weight: 700; color: var(--ink); margin: 8px 0 28px; line-height: 1.1; }
.sum .table { display: flex; flex-direction: column; }
.sum .row { display: flex; gap: 28px; align-items: baseline; padding: 16px 0; border-top: 2px solid #3A2D4C; }
.sum .k { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 32px; font-weight: 700; color: var(--gold); width: 250px; flex: none; margin: 0; }
.sum .v { font-size: 32px; line-height: 1.3; color: var(--ink); margin: 0; }
.concept h2 { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 64px; font-weight: 700; color: var(--ink); margin: 6px 0 22px; line-height: 1.1; }
.que { background: var(--panel); border-left: 8px solid var(--violet); border-radius: 14px; padding: 20px 28px; }
.que .ql { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 26px; font-weight: 600; letter-spacing: .1em; text-transform: uppercase; color: var(--violet); margin: 0 0 4px; }
.que .qt { font-size: 35px; line-height: 1.35; color: var(--ink); margin: 0; }
.concept .lead { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 34px; font-weight: 700; color: var(--gold); margin: 28px 0 10px; }
.items { display: flex; flex-direction: column; gap: 14px; }
.item { display: flex; gap: 24px; align-items: baseline; }
.item .it { font-size: 35px; font-weight: 600; color: var(--gold); width: 290px; flex: none; margin: 0; line-height: 1.3; }
.item .id { font-size: 35px; line-height: 1.3; color: var(--body); margin: 0; }
.que, .items { animation: rise .45s ease both; }
.items { animation-delay: .12s; }
@keyframes rise { from { opacity: 0; transform: translateY(14px); } }
""")

css = open(os.path.join(ROOT, "project/deck.css"), encoding="utf-8").read()
out = ['<!DOCTYPE html><html><head><meta charset="utf-8"><style>', css,
       'body{margin:0;background:#000}section{width:1440px;height:1080px;box-sizing:border-box;position:relative;overflow:hidden;margin-bottom:20px}*{animation:none!important}</style></head><body>']
for s in order: out.append(open(os.path.join(ROOT, f"project/slides/{s}.html"), encoding="utf-8").read())
open(os.path.join(ROOT, "preview.html"), "w", encoding="utf-8").write("\n".join(out) + "</body></html>")
print("ok", order)
