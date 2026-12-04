#!/usr/bin/env python3
"""
Genera los diagramas de clases UML del Proyecto 3 a partir del código compilado (javap) y de las fuentes.
Así los diagramas siempre coinciden con la implementación. Requiere JDK (javap) y Graphviz (dot).

Uso (desde la carpeta ClubDeportivo, después de compilar a bin/):
    python3 Diagramas/Proyecto3/generar_diagramas.py bin src Diagramas/Proyecto3

El diagrama de alto nivel de la interfaz (interfaz_alto_nivel.dot) está hecho a mano y no lo toca este script.
Produce, para cada diagrama, la fuente .dot (editable) y las imágenes .png y .pdf.
"""
import os
import re
import subprocess
import sys

CLASES, FUENTES, SALIDA = sys.argv[1], sys.argv[2], sys.argv[3]
EXCLUIR = ("club.consola.",)  # la consola del Proyecto 2 no hace parte de la entrega 3

# ------------------------------------------------------------------ lectura de clases con javap
def listar_clases():
    nombres = []
    for raiz, _, archivos in os.walk(CLASES):
        for a in archivos:
            if a.endswith(".class"):
                rel = os.path.relpath(os.path.join(raiz, a), CLASES)[:-6].replace(os.sep, ".")
                if rel.startswith("club.") and not rel.startswith(EXCLUIR) and not re.search(r"\$\d", rel):
                    nombres.append(rel)
    return sorted(nombres)


def javap(nombres):
    salida = subprocess.run(["javap", "-p", "-cp", CLASES] + nombres, capture_output=True, text=True).stdout
    clases, actual = {}, None
    for linea in salida.splitlines():
        linea = linea.strip()
        m = re.match(r"(?:public |protected |private )?(?:static )?(?:final )?(?:abstract )?(class|interface|enum) ([\w.$]+)(<.*?>)?"
                     r"(?: extends ([\w.$<>, ?]+?))?(?: implements ([\w.$<>, ?]+))? \{", linea)
        if m:
            nombre = m.group(2)
            actual = {"tipo": m.group(1), "abstracta": " abstract " in " " + linea, "extiende": (m.group(4) or "").split("<")[0],
                      "implementa": [x.strip().split("<")[0] for x in (m.group(5) or "").split(",") if x.strip()],
                      "campos": [], "metodos": []}
            clases[nombre] = actual
            continue
        if actual is None or linea in ("}", "") or linea.startswith("Compiled from") or linea.startswith("static {}"):
            continue
        linea = linea.rstrip(";")
        if "serialVersionUID" in linea or "$" in linea.split("(")[0] or "lambda$" in linea:
            continue
        if "(" in linea:
            actual["metodos"].append(linea)
        else:
            actual["campos"].append(linea)
    return clases


def simple(t):
    return re.sub(r"\b(?:[a-z_][\w]*\.)+", "", t).replace("$", ".")


VIS = {"public": "+", "protected": "#", "private": "-"}


def miembro(texto, nombre_clase):
    vis = "~"
    for k, v in VIS.items():
        if texto.startswith(k + " "):
            vis, texto = v, texto[len(k) + 1:]
            break
    estatico = texto.startswith("static ")
    texto = re.sub(r"^(static |final |abstract |synchronized )+", "", texto)
    texto = simple(texto)
    if "(" in texto:
        cabeza, params = texto.split("(", 1)
        params = params.rstrip(")")
        partes = cabeza.rsplit(" ", 1)
        if len(partes) == 1:
            ret, nom = "", partes[0]
        else:
            ret, nom = partes
        if nom == nombre_clase.split(".")[-1]:
            ret = ""
        p = ", ".join(x.strip() for x in re.split(r",(?![^<]*>)", params) if x.strip())
        s = f"{vis} {nom}({p})" + (f" : {ret}" if ret else "")
    else:
        partes = texto.rsplit(" ", 1)
        s = f"{vis} {partes[-1]} : {partes[0]}" if len(partes) == 2 else f"{vis} {texto}"
    return s, estatico


def html(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


# ------------------------------------------------------------------ dependencias desde las fuentes
def fuentes_por_clase():
    textos = {}
    for raiz, _, archivos in os.walk(FUENTES):
        for a in archivos:
            if a.endswith(".java"):
                ruta = os.path.join(raiz, a)
                nombre = os.path.relpath(ruta, FUENTES)[:-5].replace(os.sep, ".")
                with open(ruta, encoding="utf-8") as f:
                    textos[nombre] = re.sub(r"//.*|/\*.*?\*/", "", f.read(), flags=re.S)
    return textos


# ------------------------------------------------------------------ dibujo
COLOR_PAQUETE = {
    "club.interfaz": "#E8F0FA", "club.interfaz.comun": "#EEF6EE", "club.interfaz.graficas": "#FFF6E0",
    "club.interfaz.socio": "#F5EEF8", "club.interfaz.empleado": "#FDEDEC", "club.interfaz.administrador": "#EAF2F8",
    "club.modelo.analitica": "#FFF3E0",
}


def paquete(nombre):
    return nombre.rsplit(".", 1)[0]


def nodo(nombre, c, detallado):
    corto = nombre.split(".")[-1].replace("$", ".")
    estereo = "&lt;&lt;interface&gt;&gt;<br/>" if c["tipo"] == "interface" else "&lt;&lt;enum&gt;&gt;<br/>" if c["tipo"] == "enum" else (
        "&lt;&lt;abstract&gt;&gt;<br/>" if c["abstracta"] else "")
    color = COLOR_PAQUETE.get(paquete(nombre), "#F4F6F8")
    titulo = f'<tr><td bgcolor="{color}">' + (f'<font point-size="10">{estereo}</font>' if estereo else "") + f'<b>{html(corto)}</b></td></tr>'
    if not detallado:
        return f'<<table border="0" cellborder="1" cellspacing="0" cellpadding="4">{titulo}</table>>'
    filas = []
    campos = [miembro(x, nombre) for x in c["campos"]] if c["tipo"] != "enum" else []
    metodos = [miembro(x, nombre) for x in c["metodos"] if not re.search(r"\bvalues\(|valueOf\(", x)]
    def bloque(lista):
        if not lista:
            return '<tr><td align="left"> </td></tr>'
        lineas = "".join(f'<tr><td align="left" balign="left">{"<u>" if e else ""}{html(t)}{"</u>" if e else ""}</td></tr>' for t, e in lista)
        return f'<tr><td><table border="0" cellborder="0" cellspacing="0" cellpadding="1">{lineas}</table></td></tr>'
    filas.append(bloque(campos))
    filas.append(bloque(metodos))
    return f'<<table border="0" cellborder="1" cellspacing="0" cellpadding="3">{titulo}{"".join(filas)}</table>>'


def tipos_referenciados(texto, conocidas):
    return {k for k in conocidas if re.search(r"\b" + re.escape(k.split(".")[-1]) + r"\b", texto)}


def asociaciones(nombre, c, conocidas):
    """Campos cuyo tipo (o tipo genérico) es una clase del sistema: devuelve (destino, multiplicidad, nombre del campo)."""
    res = []
    for campo in c["campos"]:
        if " static " in " " + campo + " ":
            continue
        tipo, nom = campo.rsplit(" ", 1)
        tipo = re.sub(r"^(public |protected |private |final |transient )+", "", tipo)
        coleccion = bool(re.match(r"java\.util\.(List|Set|Map|Collection)", tipo))
        for destino in re.findall(r"club\.[\w.$]+", tipo):
            if destino in conocidas and destino != nombre:
                res.append((destino, "*" if coleccion else "1", nom))
    return res


def generar(nombre_archivo, titulo, seleccion, clases, textos, detallado, externas=(), dependencias=True, rankdir="TB", agrupar=True,
            tam=None, filtro=lambda origen, destino: True, filtro_asoc=lambda origen, destino: True, etiquetas=True, columnas=0, columnas_paquete=0):
    conocidas = set(clases)
    lineas = [f'digraph "{nombre_archivo}" {{', f'  graph [rankdir={rankdir}, fontname="Helvetica", fontsize=20, labelloc=t, label="{titulo}", '
              f'nodesep=0.35, ranksep=0.6, splines=true, newrank=true{", size=" + chr(34) + tam + chr(34) if tam else ""}];',
              '  node [shape=plaintext, fontname="Helvetica", fontsize=10];', '  edge [fontname="Helvetica", fontsize=9];']
    por_paquete = {}
    for n in seleccion:
        por_paquete.setdefault(paquete(n), []).append(n)
    for i, (paq, nombres) in enumerate(sorted(por_paquete.items())):
        if agrupar:
            lineas.append(f'  subgraph "cluster_{i}" {{ label="{paq}"; style="rounded,dashed"; color="#9AA5B1"; fontsize=12;')
        for n in nombres:
            lineas.append(f'    "{n}" [label={nodo(n, clases[n], detallado)}];')
        if agrupar:
            lineas.append("  }")
    for n in externas:
        lineas.append(f'  "{n}" [label=<<table border="0" cellborder="1" cellspacing="0" cellpadding="4"><tr><td bgcolor="#FFFFFF"><i>{html(n.split(".")[-1])}</i></td></tr></table>>];')
    visibles = set(seleccion) | set(externas)
    dibujadas = set()
    for n in seleccion:
        c = clases[n]
        if c["extiende"] in visibles:
            lineas.append(f'  "{n}" -> "{c["extiende"]}" [arrowhead=empty];')
            dibujadas.add((n, c["extiende"]))
        for it in c["implementa"]:
            if it in visibles:
                lineas.append(f'  "{n}" -> "{it}" [arrowhead=empty, style=dashed];')
                dibujadas.add((n, it))
        for destino, mult, campo in asociaciones(n, c, conocidas):
            if destino in visibles and (n, destino) not in dibujadas and filtro_asoc(n, destino):
                if etiquetas:
                    lineas.append(f'  "{n}" -> "{destino}" [arrowhead=vee, headlabel="{mult}", label=" {campo}", labeldistance=1.6];')
                else:
                    lineas.append(f'  "{n}" -> "{destino}" [arrowhead=vee];')
                dibujadas.add((n, destino))
        if dependencias:
            base = n.split("$")[0]
            for destino in sorted(tipos_referenciados(textos.get(base, ""), visibles)):
                if destino != n and destino.split("$")[0] != base and (n, destino) not in dibujadas and "$" not in destino \
                        and filtro(n, destino):
                    lineas.append(f'  "{n}" -> "{destino}" [arrowhead=vee, style=dashed, color="#7B8794"];')
                    dibujadas.add((n, destino))
    if columnas:
        # Cuadrícula: aristas invisibles de cada clase a la que va «columnas» posiciones después, para que el diagrama
        # se reparta en filas y quepa legible en una página.
        for i in range(len(seleccion) - columnas):
            lineas.append(f'  "{seleccion[i]}" -> "{seleccion[i + columnas]}" [style=invis, weight=10];')
    if columnas_paquete:
        # Cuadrícula dentro de cada paquete: evita que los paquetes sin relaciones internas queden en una sola fila larga.
        for nombres in por_paquete.values():
            for i in range(len(nombres) - columnas_paquete):
                lineas.append(f'  "{nombres[i]}" -> "{nombres[i + columnas_paquete]}" [style=invis];')
    lineas.append("}")
    ruta = os.path.join(SALIDA, nombre_archivo)
    with open(ruta + ".dot", "w", encoding="utf-8") as f:
        f.write("\n".join(lineas))
    for formato in ("png", "pdf"):
        extra = ["-Gdpi=130"] if formato == "png" else []
        subprocess.run(["dot", "-T" + formato] + extra + [ruta + ".dot", "-o", ruta + "." + formato], check=True)
    print("generado", ruta)


def main():
    os.makedirs(SALIDA, exist_ok=True)
    clases = javap(listar_clases())
    textos = fuentes_por_clase()
    interfaz = [n for n in clases if n.startswith("club.interfaz") and "$" not in n]
    dominio_usado = sorted({d for n in interfaz for d in tipos_referenciados(textos.get(n, ""), [k for k in clases if k.startswith("club.mod") and "$" not in k])})

    # 1. Alto nivel de la interfaz: todas sus clases y las clases del dominio con las que se conecta.
    corto = lambda x: x.split(".")[-1]
    dominio_clave = ("SistemaClub", "AnaliticaClub", "ArchivoPlano", "DatosIniciales", "Usuario", "Socio", "Empleado", "Administrador",
                     "Transaccion", "TorneoInterno", "Competencia", "Reserva", "PartidoPractica")
    utilidades = ("ModeloTabla", "Selector", "Campos", "Formulario", "Estilo", "Dialogos", "Textos", "Accion", "Refrescable")
    def dep_alto(o, d):
        if corto(o).startswith("Ventana"):
            return corto(d).startswith("Panel") or corto(d).startswith("Ventana") or corto(d) in ("Socio", "Empleado", "Administrador", "Usuario", "ContextoClub")
        if corto(d) in ("Socio", "Empleado", "Administrador", "Usuario"):
            return False
        return d.startswith("club.mod") or d.startswith("club.persistencia")
    generar("interfaz_clases_generado", "Interfaz gráfica: todas las clases y sus relaciones (generado del código)", interfaz, clases, textos, False,
            externas=[d for d in dominio_usado + ["club.persistencia.ArchivoPlano", "club.persistencia.DatosIniciales"] if corto(d) in dominio_clave],
            rankdir="LR", filtro=dep_alto,
            filtro_asoc=lambda o, d: corto(d) not in utilidades and corto(d) not in ("Socio", "Usuario", "Empleado", "Administrador", "Reloj"))
    # 2. Detallados de la interfaz (atributos y métodos), por paquete para que se puedan leer.
    generar("interfaz_detallado_base", "Interfaz gráfica (detallado): ventanas y paneles base",
            [n for n in interfaz if paquete(n) == "club.interfaz"], clases, textos, True, dependencias=False, columnas=3)
    generar("interfaz_detallado_comun", "Interfaz gráfica (detallado): componentes y paneles compartidos",
            [n for n in interfaz if paquete(n) == "club.interfaz.comun"], clases, textos, True, dependencias=False, columnas=4,
            externas=["club.interfaz.PanelSeccion"])
    for paq, titulo in (("club.interfaz.socio", "socio"), ("club.interfaz.empleado", "empleado y entrenador"), ("club.interfaz.administrador", "administrador")):
        generar("interfaz_detallado_" + paq.split(".")[-1], "Interfaz gráfica (detallado): ventana y paneles del " + titulo,
                [n for n in interfaz if paquete(n) == paq], clases, textos, True,
                externas=["club.interfaz.PanelSeccion", "club.interfaz.VentanaPrincipal"], dependencias=False, columnas=3)
    generar("interfaz_detallado_graficas", "Visualizaciones (detallado): gráficas con JFreeChart, mapa de calor en Java2D, panel de filtros y analítica del dominio",
            [n for n in interfaz if paquete(n) == "club.interfaz.graficas"] + [n for n in clases if n.startswith("club.modelo.analitica")],
            clases, textos, True, externas=["club.interfaz.PanelSeccion", "club.modelo.SistemaClub"], dependencias=True)
    # 3. Alto nivel del sistema completo (todas las clases, agrupadas por paquete).
    todas = [n for n in clases if "$" not in n]
    generar("sistema_alto_nivel", "Club Deportivo Séneca: todas las clases del sistema y sus relaciones (alto nivel)", todas, clases, textos, False,
            dependencias=False, rankdir="TB", etiquetas=False, columnas_paquete=5,
            # La interfaz se conecta con el dominio solo por ContextoClub -> SistemaClub; el resto de sus
            # referencias al dominio están en el diagrama de alto nivel de la interfaz.
            filtro_asoc=lambda o, d: not (o.startswith("club.interfaz") and not d.startswith("club.interfaz")) or o.endswith("ContextoClub"))


if __name__ == "__main__":
    main()
