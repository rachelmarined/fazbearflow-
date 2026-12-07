import json, os, html
ROOT = os.path.dirname(os.path.abspath(__file__))
E = html.escape

LEFT = [
 ("Herencia y abstracción", [
  ("Clase base del juego", "para obligar a que todo juego tenga los mismos pasos y reusar el molde en otro rompecabezas."),
  ("Base de niveles", "porque las 5 noches tienen la misma estructura: no repito código y agregar una noche es fácil."),
  ("Base de pantallas", "porque las 9 pantallas abren y cierran igual: lo escribo una vez y no olvido liberar memoria."),
  ("Elementos del juego", "porque todo lo del tablero se dibuja: si todos heredan de uno, los puedo tratar igual.")]),
 ("Polimorfismo", [
  ("Por qué", "para no llenar el código de if preguntando qué es cada cosa. Si agrego un elemento, el dibujo no cambia.")]),
 ("Recursividad", [
  ("En archivos", "porque una carpeta puede tener carpetas adentro y no sé cuántas: la recursión llega hasta el fondo sola."),
  ("En la lógica", "porque el tubo puede dar muchas vueltas: la recursión prueba cada camino sola.")]),
 ("Pilas", [
  ("Navegación", "porque regresar siempre vuelve a la última pantalla, y eso es justo lo que hace una pila."),
  ("Acciones", "porque deshacer siempre quita lo último que hice, y la pila saca primero lo último.")]),
]
RIGHT = [
 ("Colas", [
  ("Eventos del juego", "para que ninguna jugada se pierda ni se procese en desorden si el jugador toca rápido."),
  ("Sonidos", "para que pedir un sonido no haga esperar al juego: se forma y el hilo de audio lo toca."),
  ("Mensajes", "para que si llegan varios avisos juntos no se tapen y se lean todos.")]),
 ("Hilos", [
  ("Temporizador", "para que el tiempo corra exacto aunque la pantalla esté ocupada dibujando."),
  ("Audio", "porque cargar y tocar sonidos tarda: en otro hilo, el juego no se traba."),
  ("Lógica", "para que revisar el tablero no congele el dibujo mientras el jugador arrastra.")]),
 ("Archivos binarios", [
  ("Guardar y recuperar", "porque guarda el objeto completo de una vez y el jugador no puede editarlo a mano para hacer trampa."),
  ("Sobrevive al cierre", "para no perder el progreso aunque se cierre de golpe: por eso guardo cada 20 s y al salir."),
  ("No existe o dañado", "para que un archivo malo no tumbe el juego: mejor aviso o creo uno nuevo.")]),
]

def col(groups):
    out = []
    for g, rows in groups:
        out.append(f'<h3 class="g">{E(g)}</h3>')
        for k, v in rows:
            out.append(f'<p class="r"><span class="k">{E(k)}:</span> {E(v)}</p>')
    return "\n".join(out)

slide = f'''<section id="resumen" class="one">
<h1>Por qué lo usé</h1>
<div class="cols">
<div class="col">
{col(LEFT)}
</div>
<div class="col">
{col(RIGHT)}
</div>
</div>
</section>'''
open(os.path.join(ROOT, "project/slides/resumen.html"), "w", encoding="utf-8", newline="\n").write(slide)

css = r""":root { --bg:#16101E; --ink:#F4EFF9; --body:#DDD4E8; --gold:#F2C14E; --violet:#C2AEF8; }
section { padding: 52px 56px; background: var(--bg); color: var(--ink); font-family: 'Inter', Arial, sans-serif; }
.one h1 { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 44px; font-weight: 700; color: var(--gold); margin: 0 0 14px; line-height: 1.1; }
.one .cols { display: grid; grid-template-columns: 1fr 1fr; gap: 44px; }
.one .g { font-family: 'Space Grotesk', Arial, sans-serif; font-size: 26px; font-weight: 700; color: var(--violet); text-transform: uppercase; letter-spacing: .06em; margin: 14px 0 6px; padding-bottom: 4px; border-bottom: 2px solid #3A2D4C; }
.one .r { font-size: 24px; line-height: 1.26; color: var(--body); margin: 0 0 7px; }
.one .k { font-weight: 600; color: var(--ink); }
"""
open(os.path.join(ROOT, "project/deck.css"), "w", encoding="utf-8", newline="\n").write(css)

d = json.load(open(os.path.join(ROOT, "project/deck.json"), encoding="utf-8"))
d["order"] = ["resumen"]
d["sections"] = {"s1": {"description": "Por qué lo usé", "start": "resumen"}}
d["cover"] = "resumen"
open(os.path.join(ROOT, "project/deck.json"), "w", encoding="utf-8", newline="\n").write(json.dumps(d, ensure_ascii=False, indent=1))

open(os.path.join(ROOT, "preview.html"), "w", encoding="utf-8").write('<!DOCTYPE html><html><head><meta charset="utf-8"><style>' + css + 'body{margin:0}section{width:1440px;height:1080px;box-sizing:border-box;overflow:hidden}</style></head><body>' + slide + '</body></html>')
print("ok")
