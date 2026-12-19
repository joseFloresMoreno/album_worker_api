"""Construye Unidad 4/visual_plan.json de Desarrollo de Software Web II.

Uso: python build_plan_web4.py "<ruta a Unidad 4>"
"""
import html
import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import snippets_web4 as S  # noqa: E402

UNIDAD = Path(sys.argv[1])

KW = {"public", "private", "protected", "static", "final", "class", "interface", "extends", "implements",
      "return", "new", "throws", "throw", "if", "else", "try", "catch", "null", "true", "false", "this",
      "void", "String", "List", "const", "let", "var", "async", "await", "function", "export", "import",
      "from"}
TOKEN = re.compile(r"(?P<cm>//[^\n]*)|(?P<str>\"[^\"\n]*\"|`[^`]*`)|(?P<num>\b\d+(?:\.\d+)?\b)"
                   r"|(?P<id>[A-Za-z_$@][\w$]*)(?P<call>\s*\()?")


def hl(code):
    out, pos = [], 0
    for m in TOKEN.finditer(code):
        out.append(html.escape(code[pos:m.start()]))
        if m.group("cm"):
            out.append(f'<span class="c-cm">{html.escape(m.group("cm"))}</span>')
        elif m.group("str"):
            out.append(f'<span class="c-str">{html.escape(m.group("str"))}</span>')
        elif m.group("num"):
            out.append(f'<span class="c-num">{m.group("num")}</span>')
        else:
            ident, call = m.group("id"), m.group("call") or ""
            if ident in KW:
                out.append(f'<span class="c-kw">{ident}</span>')
            elif call or ident.startswith("@"):
                out.append(f'<span class="c-fn">{html.escape(ident)}</span>')
            else:
                out.append(html.escape(ident))
            out.append(html.escape(call))
        pos = m.end()
    out.append(html.escape(code[pos:]))
    res = "".join(out)
    assert html.unescape(re.sub(r"<[^>]+>", "", res)) == code, "el resaltado alteró el código"
    return res


def esc(code):
    return html.escape(code)


def notes(*p):
    return "".join(f"<p>{x}</p>" for x in p)


SHORT = {"c-kw": "c-k", "c-fn": "c-f", "c-str": "c-s", "c-num": "c-n", "c-cm": "c-c"}


def s(archetype, title, slots, nota):
    # la plantilla a07-code usa clases cortas (c-k, c-f...); code-criteria usa las largas
    if archetype == "code":
        for a, b in SHORT.items():
            slots["CODE"] = slots["CODE"].replace(f'class="{a}"', f'class="{b}"')
    return {"archetype": archetype, "title": title, "notes": nota, "slots": slots}


def rows(*filas):
    return [{"cells": "".join(f"<td>{c}</td>" for c in f)} for f in filas]


def th(*cols):
    return "".join(f"<th>{c}</th>" for c in cols)


def opts(correcta, *textos):
    return [{"key": k, "text": t, "correct": "1" if k == correcta else "0"} for k, t in zip("ABCD", textos)]


def rd(*items):
    return "".join(f'<div class="rd-item"><span class="rd-status {st}">{lab}</span><h4>{h}</h4><p>{p}</p></div>'
                   for st, lab, h, p in items)


U = "Unidad 4"
slides = []

# ───────────────────────── Apertura ─────────────────────────
slides.append(s("cover", "Seguridad y aplicaciones full-stack", {
    "EYEBROW": "UNIDAD 4 · DESARROLLO DE SOFTWARE WEB II",
    "TITLE": "Seguridad y<br><em>aplicaciones full-stack</em>",
    "SUBTITLE": "Spring Security 7, APIs con JWT y un frontend React que las consume",
    "BG_IMAGE": "",
    "CHIPS": [{"label": "Spring Security", "accent": "a1"}, {"label": "JWT", "accent": "a2"},
              {"label": "React", "accent": "a3"}],
}, notes(
    "Bienvenidos a la Unidad 4, la última del curso. Hasta ahora construimos un Sistema de Biblioteca que funciona: tiene vistas, controladores, servicios y una base de datos detrás. Pero hay una pregunta que todavía no respondimos en serio: ¿quién puede hacer qué dentro de ese sistema?",
    "Hoy vamos a responderla con Spring Security, el estándar de la industria para proteger aplicaciones Java. Y no nos vamos a quedar ahí: vamos a convertir la biblioteca en una API REST segura con tokens JWT, y vamos a ver cómo un frontend en React inicia sesión y la consume.",
    "Un detalle importante antes de partir: todo el código que van a ver en esta presentación lo compilé y lo probé con las versiones vigentes, Spring Boot 4.2 y Spring Security 7.2, más React 19. No es código de un tutorial antiguo; es lo que van a encontrar hoy si crean un proyecto nuevo.",
    "Partamos mirando el mapa de la sesión.",
)))

slides.append(s("toc", "Mapa de la sesión", {
    "TAG_LEFT": U, "TITLE": "Mapa de la sesión", "TAG_RIGHT": "6 bloques", "ROWS": "2", "COLS": "3",
    "ITEMS": [
        {"num": "01", "icon": "inrunzby", "title": "Spring Security", "desc": "Qué es, qué resuelve y cómo funciona por dentro.", "chips": "Fundamentos"},
        {"num": "02", "icon": "msoeawqm", "title": "Configuración moderna", "desc": "Filtros, usuarios desde JPA, BCrypt, CSRF y CORS.", "chips": "Security 7.2"},
        {"num": "03", "icon": "wxnxiano", "title": "APIs con JWT", "desc": "Sesión frente a token, emitir y validar el JWT.", "chips": "Sin estado"},
        {"num": "04", "icon": "qhgmphtg", "title": "React consume la API", "desc": "Contexto, interceptor de Axios y hooks propios.", "chips": "React 19"},
        {"num": "05", "icon": "usownftb", "title": "Laboratorio", "desc": "Biblioteca segura de punta a punta.", "chips": "Práctica"},
        {"num": "06", "icon": "lupuorrc", "title": "Proyección", "desc": "Amenazas cubiertas y ruta para seguir.", "chips": "Cierre"},
    ],
}, notes(
    "Este es el recorrido de hoy, en seis bloques. Los dos primeros son el corazón de la unidad: qué es Spring Security, por qué conviene usarlo en vez de programar la seguridad a mano, y cómo se configura hoy, porque cambió bastante respecto del proyecto que vimos en la Unidad 1.",
    "En el tercer bloque pasamos de las páginas Thymeleaf a una API REST, y ahí aparece el JWT. En el cuarto, React se conecta a esa API. Luego viene el laboratorio, y cerramos con un mapa de las amenazas que quedan cubiertas y hacia dónde seguir estudiando.",
    "Antes de entrar, ubiquemos dónde estamos parados respecto de las unidades anteriores.",
)))

slides.append(s("principle", "De dónde venimos", {
    "TAG_LEFT": "Contexto", "TITLE": "De dónde venimos", "TAG_RIGHT": "U1 → U4", "GHOST": "U4",
    "KICKER": "La pieza que faltaba",
    "PRINCIPLE": "Un sistema que funciona todavía no es un sistema seguro",
    "PRINCIPLE_BODY": "Ya sabemos crear vistas, controladores y acceso a datos. Esta unidad agrega la capa que decide quién entra y qué puede hacer, y abre el backend a un frontend moderno.",
    "LIST_TITLE": "Lo que ya construimos",
    "FACTORS": [
        {"name": "Unidad 1 · Java Web", "text": "Servlets, JSP y su ciclo de vida.", "color": "var(--a1)"},
        {"name": "Unidad 2 · MVC y framework", "text": "Spring MVC, Thymeleaf y validación.", "color": "var(--a2)"},
        {"name": "Unidad 3 · Acceso a datos", "text": "DAO, DTO y Spring Data JPA.", "color": "var(--a3)"},
    ],
    "EXAMPLES": [
        {"tag": "Nuevo en U4", "value": "7.2", "label": "Spring Security", "desc": "Con Spring Boot 4.2", "color": "var(--a1)"},
        {"tag": "Nuevo en U4", "value": "19", "label": "React", "desc": "Frontend que consume la API", "color": "var(--a2)"},
    ],
}, notes(
    "Hagamos memoria. En la Unidad 1 entendimos cómo funciona una aplicación web en Java con Servlets y JSP. En la Unidad 2 ordenamos el código con MVC usando Spring. Y en la Unidad 3 separamos el acceso a datos con DAO, DTO y Spring Data JPA.",
    "El resultado es un sistema que funciona. Pero funcionar no es lo mismo que ser seguro. Hoy cualquier persona que conozca la URL para eliminar un libro podría intentar llamarla. Esa es la pieza que falta, y es la que más se nota cuando algo sale mal en producción.",
    "Recuerden además que la Síntesis de la Unidad 3 ya nos dejó una pista: el DTO existe, entre otras cosas, para no enviar la contraseña al cliente. Hoy cerramos ese círculo protegiendo la contraseña también en la base de datos.",
    "Entremos entonces al primer bloque: qué es Spring Security.",
)))

# ───────────────────────── Bloque 1 ─────────────────────────
slides.append(s("section", "Spring Security", {
    "PART_LABEL": "Bloque 01",
    "TITLE": "Spring Security",
    "SUBTITLE": "Qué es, qué beneficios trae y cómo decide en cada petición",
    "AGENDA": [{"label": "1.1", "text": "Qué es"}, {"label": "1.2", "text": "Beneficios"},
               {"label": "1.3", "text": "Autenticar y autorizar"}, {"label": "1.4", "text": "La cadena de filtros"}],
}, notes(
    "Primer bloque. Vamos a construir el modelo mental antes de escribir una sola línea de configuración, porque Spring Security tiene fama de difícil justamente cuando se copia código sin entender qué pasa por dentro.",
    "Veremos qué es, por qué conviene usarlo, la diferencia entre autenticar y autorizar, y el recorrido de una petición por la cadena de filtros.",
)))

slides.append(s("concept-cards", "Qué es Spring Security", {
    "TAG_LEFT": "Definición", "TITLE": "Qué es Spring Security", "TAG_RIGHT": "1.1", "COLS": "4",
    "CARDS": [
        {"badge": "¿QUIÉN?", "title": "Autenticación", "body": "Verifica la identidad: formulario, token JWT, OAuth2 con Google o LDAP corporativo.", "note_label": "Pieza", "note": "AuthenticationManager"},
        {"badge": "¿QUÉ PUEDE?", "title": "Autorización", "body": "Decide el acceso por URL o por método según roles y reglas.", "note_label": "Pieza", "note": "hasRole y @PreAuthorize"},
        {"badge": "ATAQUES", "title": "Protección incluida", "body": "CSRF, fijación de sesión, cabeceras seguras y contraseñas con hash.", "note_label": "Estado", "note": "Activa por defecto"},
        {"badge": "ESTÁNDARES", "title": "Integración", "body": "JPA, JWT, OAuth2, OpenID Connect y, desde la versión 7, factores múltiples.", "note_label": "Proyecto", "note": "Parte oficial de Spring"},
    ],
}, notes(
    "Spring Security es el módulo oficial de Spring para proteger aplicaciones. Lo más útil es pensarlo en cuatro capacidades.",
    "La primera es la autenticación, que responde ¿quién eres? Puede ser con un formulario, con un token JWT, con una cuenta de Google vía OAuth2 o contra el directorio de una empresa. La segunda es la autorización, que responde ¿qué puedes hacer?, ya sea por URL o directamente sobre un método del servicio.",
    "La tercera es la que más se subestima: trae protección contra ataques conocidos activada por defecto, como CSRF, fijación de sesión y cabeceras de seguridad. Y la cuarta es que habla los estándares de la industria. De hecho, la versión 7 incorporó soporte para autenticación de múltiples factores, y eso lo vamos a ver aparecer en nuestras pruebas.",
    "Ahora, si todo esto se puede programar a mano con un filtro y un if, ¿por qué usar el framework? Veamos los beneficios.",
)))

slides.append(s("bento", "Beneficios de no hacerlo a mano", {
    "TAG_LEFT": "Beneficios", "TITLE": "Beneficios de no hacerlo a mano", "TAG_RIGHT": "1.2",
    "TILES": [
        {"variant": "accent", "col": "1 / 4", "row": "1 / 4", "icon": "inrunzby", "tag": "SEGURO POR DEFECTO", "stat": "", "unit": "",
         "title": "Agregar el starter ya protege todo", "body": "Sin configurar nada, cada URL exige login y se genera una contraseña temporal. Se abre lo que se decide abrir, no al revés.", "foot": "Principio: denegar por defecto"},
        {"variant": "", "col": "4 / 7", "row": "1 / 4", "icon": "msoeawqm", "tag": "DECLARATIVO", "stat": "", "unit": "",
         "title": "Reglas legibles en un solo lugar", "body": "Las reglas de acceso viven en un bean de configuración y no repartidas en cada controlador.", "foot": "Fácil de auditar"},
        {"variant": "", "col": "1 / 3", "row": "4 / 7", "icon": "wxnxiano", "tag": "MANTENIDO", "stat": "", "unit": "",
         "title": "Parches de seguridad", "body": "Las vulnerabilidades se corrigen en una nueva versión, no en tu código.", "foot": ""},
        {"variant": "", "col": "3 / 5", "row": "4 / 7", "icon": "psnhyobz", "tag": "PROBABLE", "stat": "", "unit": "",
         "title": "Se prueba con JUnit", "body": "spring-security-test simula usuarios y tokens en las pruebas.", "foot": ""},
        {"variant": "", "col": "5 / 7", "row": "4 / 7", "icon": "gqdnbnwt", "tag": "EXTENSIBLE", "stat": "", "unit": "",
         "title": "Crece con el proyecto", "body": "Del login con formulario a OAuth2 sin reescribir la app.", "foot": ""},
    ],
}, notes(
    "Estos son los beneficios concretos de usar Spring Security en vez de inventar nuestra propia seguridad.",
    "El más importante está a la izquierda: es seguro por defecto. Basta agregar el starter para que todas las URL pidan inicio de sesión. Después nosotros decidimos qué abrir. Es el principio de denegar por defecto, y evita el error clásico de olvidar proteger una ruta nueva.",
    "Además es declarativo: las reglas quedan en un solo lugar y se leen como una lista. Está mantenido por el equipo de Spring, así que cuando aparece una vulnerabilidad se corrige actualizando una versión. Se puede probar con JUnit, que es justamente lo que hice para preparar esta clase. Y crece con el proyecto: el mismo modelo sirve para un formulario simple o para iniciar sesión con Google.",
    "Para usarlo bien, hay dos palabras que no podemos confundir: autenticación y autorización.",
)))

slides.append(s("comparison", "Autenticar no es autorizar", {
    "TAG_LEFT": "Conceptos", "TITLE": "Autenticar no es autorizar", "TAG_RIGHT": "1.3", "VS_LABEL": "→",
    "LEFT_LABEL": "PRIMERO", "LEFT_TITLE": "Autenticación",
    "LEFT_BODY": "Comprueba que eres quien dices ser: credenciales válidas o un token con firma correcta.",
    "LEFT_EXAMPLE": "Ana envía un token falso o vencido: la API responde 401.",
    "RIGHT_LABEL": "DESPUÉS", "RIGHT_TITLE": "Autorización",
    "RIGHT_BODY": "Con la identidad ya confirmada, decide si ese rol puede hacer esa acción.",
    "RIGHT_EXAMPLE": "Ana, con rol USER, intenta borrar un libro: la API responde 403.",
    "LEFT_POINTS": [{"text": "Pregunta: ¿quién eres?"}, {"text": "Falla con 401 Unauthorized"}],
    "RIGHT_POINTS": [{"text": "Pregunta: ¿qué puedes hacer?"}, {"text": "Falla con 403 Forbidden"}],
    "RIGHT_TAGS": [{"text": "hasRole"}, {"text": "@PreAuthorize"}],
}, notes(
    "Esta distinción aparece en todas las entrevistas técnicas, así que vale la pena dejarla clarísima. La autenticación va primero y responde ¿quién eres? Si las credenciales no calzan o el token es falso, la respuesta es 401, que a pesar del nombre Unauthorized significa no autenticado.",
    "La autorización viene después: ya sé que eres Ana, ahora decido si Ana puede hacer esto. Si no tiene el rol necesario, la respuesta es 403 Forbidden.",
    "Los dos ejemplos de la diapositiva no son inventados: son casos que probé contra la API de demostración. Un token con la firma alterada devolvió 401, y Ana, con rol USER, intentando borrar un libro recibió 403. Esa diferencia es útil para depurar: un 401 dice revisa el login o el token; un 403 dice revisa los roles.",
    "¿Y dónde ocurre todo esto dentro de Spring? En una cadena de filtros que se ejecuta antes de llegar al controlador.",
)))

slides.append(s("timeline", "El viaje de una petición", {
    "TAG_LEFT": "Arquitectura", "TITLE": "El viaje de una petición", "TAG_RIGHT": "1.4",
    "LEAD": "Spring Security es una cadena de filtros que corre antes del DispatcherServlet de la Unidad 2.",
    "COLS": "5",
    "STEPS": [
        {"n": "1", "phase": "Entrada", "title": "Llega la petición", "desc": "GET /api/libros con su cabecera Authorization.", "output": "HttpServletRequest"},
        {"n": "2", "phase": "Filtros", "title": "CORS y CSRF", "desc": "Revisan el origen y, si hay sesión, el token anti-falsificación.", "output": "Origen válido"},
        {"n": "3", "phase": "Autenticación", "title": "¿Quién eres?", "desc": "Un filtro extrae la credencial y la valida con el AuthenticationManager.", "output": "SecurityContext"},
        {"n": "4", "phase": "Autorización", "title": "¿Qué puedes hacer?", "desc": "AuthorizationFilter compara la URL con las reglas y los roles.", "output": "Permitido o 403"},
        {"n": "5", "phase": "Destino", "title": "Controlador", "desc": "Recién aquí se ejecuta el código de LibroController.", "output": "200 con JSON"},
    ],
}, notes(
    "Esta es la idea que ordena todo lo demás. En la Unidad 2 vimos que el DispatcherServlet recibe la petición y la entrega al controlador. Spring Security se instala antes, como una cadena de filtros, y cada filtro tiene una sola responsabilidad.",
    "La petición llega, pasa por los filtros de CORS y CSRF, luego un filtro de autenticación extrae la credencial, sea el formulario o el token, y se la pasa al AuthenticationManager. Si es válida, la identidad queda guardada en el SecurityContext. Después el filtro de autorización compara la URL con nuestras reglas. Solo si todo pasa, se ejecuta el controlador.",
    "Esto tiene una consecuencia práctica muy importante: si una petición es rechazada, nuestro controlador ni se entera. La seguridad no depende de que cada programador se acuerde de poner un if.",
    "Veamos ahora con nombre y apellido las piezas que participan en este viaje.",
)))

slides.append(s("feature-matrix", "Las piezas del modelo", {
    "TAG_LEFT": "Componentes", "TITLE": "Las piezas del modelo", "TAG_RIGHT": "1.4",
    "LEAD": "Seis clases que conviene reconocer por su nombre: tres las escribimos nosotros y tres las arma Spring.",
    "HEADERS": th("Pieza", "Qué hace", "Quién la escribe"),
    "ROWS": rows(
        ("<b>SecurityFilterChain</b>", "Las reglas: qué filtros y qué URL", "<b>Nosotros</b>"),
        ("<b>UserDetailsService</b>", "Busca al usuario por su nombre", "<b>Nosotros</b>"),
        ("<b>PasswordEncoder</b>", "Genera y compara hashes", "<b>Nosotros</b>"),
        ("AuthenticationManager", "Recibe las credenciales y decide", "Spring"),
        ("SecurityContext", "Guarda quién está autenticado", "Spring"),
        ("GrantedAuthority", "Un permiso, como ROLE_ADMIN", "Spring"),
    ),
    "NOTE_LABEL": "Ojo con el prefijo",
    "NOTE": "hasRole(\"ADMIN\") busca la autoridad ROLE_ADMIN; roles(\"ADMIN\") agrega ese prefijo solo.",
}, notes(
    "Estas son las seis piezas que conviene reconocer por su nombre. Las tres primeras son las que nosotros escribimos: la SecurityFilterChain, que contiene las reglas; el UserDetailsService, que sabe buscar un usuario en nuestra base de datos; y el PasswordEncoder, que genera y compara los hashes de las contraseñas.",
    "Las otras tres las arma Spring. El AuthenticationManager recibe las credenciales y decide; el SecurityContext guarda quién está autenticado durante la petición; y cada GrantedAuthority es un permiso concreto.",
    "Un detalle que provoca muchos errores: cuando escribimos hasRole ADMIN, Spring busca una autoridad llamada ROLE_ADMIN, con prefijo. Si en la base de datos guardan ROLE_ADMIN y se lo pasan al método roles, Spring lanza una excepción porque ese método agrega el prefijo por su cuenta. Guarden el rol sin prefijo, como ADMIN o USER.",
    "Comprobemos si el concepto quedó claro con un caso.",
)))

slides.append(s("quiz", "Pregunta del bloque 1", {
    "TAG_LEFT": "Compruebo mi aprendizaje", "TITLE": "Pregunta del bloque 1", "TAG_RIGHT": "Fundamentos",
    "BADGE": "PREGUNTA 1",
    "QUESTION": "Ana inicia sesión correctamente con rol USER y envía DELETE /api/libros/1. ¿Qué responde la API?",
    "COLS": "2",
    "OPTIONS": opts("B",
                    "401, porque Ana no está autenticada",
                    "403, porque está autenticada pero su rol no lo permite",
                    "200, porque el controlador no revisa roles",
                    "404, porque Spring oculta la URL"),
    "EXPLANATION_LABEL": "Por qué",
    "EXPLANATION": "La identidad es válida, así que no es 401. Falla la autorización: la regla exige ADMIN y responde 403 sin llegar al controlador. Lo comprobamos en la API de demostración.",
}, notes(
    "Lean el caso con calma. Ana ya inició sesión correctamente, así que su identidad está confirmada. Tiene rol USER y quiere borrar un libro. ¿Qué responde la API? Denles unos segundos y pidan que voten.",
    "La respuesta correcta es la B: 403. No es 401, porque Ana sí está autenticada. Tampoco es 200, porque la regla se evalúa en la cadena de filtros, antes del controlador; ese es justamente el punto de la diapositiva anterior. Y Spring no inventa un 404 en este caso.",
    "Si alguien eligió la A, es la confusión más común del bloque: vuelvan a la idea de que 401 es ¿quién eres? y 403 es ¿qué puedes hacer?",
    "Con el modelo claro, pasemos a configurarlo como se hace hoy.",
)))

# ───────────────────────── Bloque 2 ─────────────────────────
slides.append(s("section", "Configuración moderna", {
    "PART_LABEL": "Bloque 02",
    "TITLE": "Configuración moderna",
    "SUBTITLE": "Spring Boot 4.2 y Spring Security 7.2, probados con código real",
    "AGENDA": [{"label": "2.1", "text": "Qué cambió"}, {"label": "2.2", "text": "Cadena de filtros"},
               {"label": "2.3", "text": "Contraseñas y usuarios"}, {"label": "2.4", "text": "CSRF y CORS"}],
}, notes(
    "Segundo bloque. Aquí pasamos del modelo al código. Y empiezo con una advertencia honesta: el proyecto de la Unidad 1 que tienen en el material, el de los cócteles con seguridad, fue escrito para Spring Boot 3.3. Si lo copian en un proyecto nuevo de hoy, no compila.",
    "Vamos a ver exactamente qué cambió, y después escribimos la configuración moderna pieza por pieza.",
)))

slides.append(s("table", "Qué cambió desde la Unidad 1", {
    "TAG_LEFT": "Actualización", "TITLE": "Qué cambió desde la Unidad 1", "TAG_RIGHT": "2.1",
    "LEAD": "Proyecto de U1 (Boot 3.3) frente a un proyecto nuevo de Spring Initializr hoy (Boot 4.2, Security 7.2).",
    "HEADERS": th("Tema", "Proyecto de U1", "Hoy"),
    "ROWS": rows(
        ("<b>Starter web</b>", "spring-boot-starter-web", "spring-boot-starter-webmvc"),
        ("<b>Rutas</b>", "new AntPathRequestMatcher(\"/x\")", "\"/x\" directo: la clase ya no existe"),
        ("<b>Sintaxis</b>", "authorizeRequests() y .and()", "Solo lambdas y authorizeHttpRequests"),
        ("<b>Usuarios</b>", "Copiados a memoria al arrancar", "UserDetailsService que consulta JPA"),
        ("<b>Contraseñas</b>", "Texto plano en la base de datos", "Hash {bcrypt} guardado"),
    ),
    "NOTE_LABEL": "Verificado",
    "NOTE": "Revisé los jar de Security 7.2.0: AntPathRequestMatcher, authorizeRequests() y .and() ya no están.",
}, notes(
    "Esta tabla compara el proyecto de la Unidad 1 con lo que genera Spring Initializr hoy. Las dos primeras filas son cambios de nombre. En Spring Boot 4 los starters se dividieron en módulos, y el clásico starter-web ahora se llama starter-webmvc. Y la clase AntPathRequestMatcher, que el proyecto de U1 usa en cada regla, fue eliminada en Spring Security 7: hoy se escribe la ruta como texto directamente.",
    "La tercera fila es de sintaxis: el estilo antiguo con authorizeRequests y punto and ya no existe. Solo queda el estilo con lambdas, que es el que ya usaban en U1, así que ahí están bien parados.",
    "Las dos últimas filas no son de versión, son de diseño, y son las más importantes. El proyecto de U1 guarda la contraseña en texto plano en la base de datos y, al arrancar, copia todos los usuarios a memoria. Eso significa que un usuario registrado después del arranque no puede entrar hasta reiniciar el servidor, y que quien lea la base de datos ve todas las contraseñas. Lo vamos a corregir en las próximas diapositivas.",
    "Empecemos por la pieza central: la cadena de filtros.",
)))

slides.append(s("code", "La cadena de filtros en código", {
    "TAG_LEFT": "Configuración", "TITLE": "La cadena de filtros en código", "TAG_RIGHT": "2.2",
    "SPLIT": "1fr 1.55fr",
    "LEAD": "Un solo bean define qué filtros se activan y qué reglas aplican, en orden.",
    "CALLOUT_LABEL": "Probado",
    "CALLOUT": "Sin token: 401. USER lee: 200. USER borra: 403. ADMIN borra: 204.",
    "FILENAME": "SecurityConfig.java",
    "CODE": hl(S.FILTER_CHAIN),
    "STEPS": [
        {"n": "1", "text": "<b>cors</b> usa la lista de orígenes permitidos."},
        {"n": "2", "text": "<b>STATELESS</b>: sin sesión en el servidor."},
        {"n": "3", "text": "Reglas de la <b>más específica a la más general</b>."},
        {"n": "4", "text": "<b>anyRequest().authenticated()</b>: lo no listado se protege."},
    ],
}, notes(
    "Esta es la configuración completa de la API de la biblioteca. Es un solo método anotado con Bean que recibe HttpSecurity y devuelve la cadena de filtros.",
    "Léanla de arriba hacia abajo. Activamos CORS para que el frontend pueda llamar a la API. Desactivamos CSRF, y en un momento vamos a ver por qué en este caso es correcto. Declaramos la política STATELESS, es decir, el servidor no guarda sesión: cada petición trae su token.",
    "Luego vienen las reglas, y el orden importa porque Spring usa la primera que coincide. El login queda abierto. Leer libros requiere USER o ADMIN. Cualquier otra operación sobre libros, como borrar, requiere ADMIN. Y la última línea es la red de seguridad: todo lo que no listamos exige autenticación. Finalmente le decimos que las credenciales vienen como token JWT.",
    "El recuadro resume lo que comprobé con pruebas automáticas. Ahora, esta cadena necesita saber cómo verificar una contraseña, y ahí está el error más grave del proyecto de U1.",
)))

slides.append(s("dodont", "Contraseñas: nunca en texto plano", {
    "TAG_LEFT": "Contraseñas", "TITLE": "Contraseñas: nunca en texto plano", "TAG_RIGHT": "2.3",
    "BAD_TITLE": "Patrón del proyecto de U1",
    "BAD_SNIPPET": esc(S.PASS_BAD),
    "GOOD_TITLE": "Solo el hash se guarda",
    "GOOD_SNIPPET": esc(S.PASS_GOOD),
    "WHY_LABEL": "Por qué",
    "WHY": "Si se filtra la base de datos, un hash BCrypt con sal no revela la contraseña. El prefijo {bcrypt} permite cambiar de algoritmo en el futuro sin romper los hashes ya guardados.",
    "BAD_POINTS": [{"text": "La BD expone todas las contraseñas"}, {"text": "Usuarios nuevos no entran hasta reiniciar"}],
    "GOOD_POINTS": [{"text": "Guardado: {bcrypt}$2a$10$…"}, {"text": "Cada hash lleva su propia sal"}],
}, notes(
    "A la izquierda está el patrón del proyecto de U1. Fíjense que sí usa BCrypt, pero en el lugar equivocado: lee la contraseña en texto plano desde la base de datos y la codifica recién al arrancar. La protección llega tarde, porque la base de datos ya contiene las contraseñas legibles.",
    "A la derecha, la forma correcta. Declaramos un PasswordEncoder delegante, que hoy usa BCrypt, y al registrar a un usuario guardamos solo el hash. Nunca la contraseña.",
    "Comprobé lo que queda guardado: un texto que empieza con llave bcrypt, luego signo pesos 2a pesos 10, que es el costo, y después la sal y el hash. Ese prefijo entre llaves es lo que hace delegante al encoder: si mañana la recomendación cambia a otro algoritmo, los hashes antiguos se siguen verificando con BCrypt y los nuevos usan el algoritmo nuevo. Y como cada hash tiene su propia sal, dos usuarios con la misma contraseña tienen hashes distintos.",
    "Con las contraseñas bien guardadas, falta que Spring sepa dónde buscar a los usuarios.",
)))

slides.append(s("code-criteria", "Usuarios desde la base de datos", {
    "TAG_LEFT": "Usuarios", "TITLE": "Usuarios desde la base de datos", "TAG_RIGHT": "2.3",
    "KICKER": "Conecta Spring Security con JPA",
    "CODE_TITLE": "JpaUserDetailsService.java",
    "CODE": hl(S.USER_DETAILS),
    "PANEL_TITLE": "Qué hace bien",
    "WHY_TITLE": "Reutiliza la Unidad 3",
    "WHY": "findByEmail es un query method de Spring Data JPA: el mismo repositorio que ya construimos, ahora al servicio de la seguridad.",
    "CRITERIA": [
        {"letter": "1", "name": "Consulta en cada login", "meta": "Usuarios nuevos entran sin reiniciar", "highlight": "hi"},
        {"letter": "2", "name": "Usa el hash guardado", "meta": "Spring llama a matches() por nosotros", "highlight": ""},
        {"letter": "3", "name": "Rol sin prefijo", "meta": "roles(\"ADMIN\") crea ROLE_ADMIN", "highlight": ""},
        {"letter": "4", "name": "Error estándar", "meta": "UsernameNotFoundException → 401", "highlight": "hi"},
    ],
}, notes(
    "Este es el reemplazo del InMemoryUserDetailsManager de U1. Implementamos la interfaz UserDetailsService, que tiene un solo método: dado un nombre de usuario, que en nuestro caso es el email, devuelve sus datos.",
    "Fíjense que usamos findByEmail, un query method de Spring Data JPA. Es exactamente lo que aprendimos en la Unidad 3: el repositorio que antes servía al CRUD ahora también sirve a la seguridad.",
    "Las ventajas están a la derecha. Como consulta la base de datos en cada inicio de sesión, un usuario recién registrado puede entrar de inmediato. Entregamos el hash guardado y Spring se encarga de compararlo con lo que escribió el usuario, nosotros nunca comparamos contraseñas a mano. El rol se guarda sin prefijo. Y si el usuario no existe, lanzamos la excepción estándar, que termina en un 401.",
    "Nos queda un tema que genera mucha confusión: CSRF, CORS y en general la configuración que rodea a la API.",
)))

slides.append(s("callouts", "CSRF, CORS y secretos", {
    "TAG_LEFT": "Protecciones", "TITLE": "CSRF, CORS y secretos", "TAG_RIGHT": "2.4",
    "LEAD": "Tres decisiones que se toman sabiendo por qué, no copiando una línea de Stack Overflow.",
    "CALLOUTS": [
        {"kind": "info", "icon": "inrunzby", "title": "CSRF: depende de la cookie", "text": "Con sesión en cookie, mantenlo activo: el navegador envía la cookie solo. Con token en la cabecera Authorization, el navegador no lo agrega solo y se puede desactivar."},
        {"kind": "warn", "icon": "msoeawqm", "title": "CORS: lista explícita", "text": "Permite solo http://localhost:5173 o tu dominio. Un asterisco abre la API a cualquier sitio. Probado: otro origen recibe 403."},
        {"kind": "danger", "icon": "wxnxiano", "title": "Secretos fuera del código", "text": "La clave que firma los JWT se lee de una variable de entorno. En el repositorio, cualquiera podría fabricar tokens válidos."},
        {"kind": "tip", "icon": "lupuorrc", "title": "Mejor que @CrossOrigin", "text": "Un CorsConfigurationSource central aplica a toda la API y Spring Security lo respeta antes de autenticar."},
    ],
}, notes(
    "Estas tres decisiones aparecen en todos los proyectos, y casi siempre se resuelven copiando una línea sin entenderla.",
    "CSRF es un ataque en que otro sitio hace que tu navegador envíe una petición a nuestra aplicación, y el navegador adjunta la cookie de sesión automáticamente. Por eso, si usan sesión con cookie, como en las páginas Thymeleaf, CSRF debe quedar activo. En nuestra API el token viaja en la cabecera Authorization, que el navegador nunca agrega por su cuenta, y por eso es correcto desactivarlo ahí. No es un truco para que funcione: es una decisión con fundamento.",
    "CORS es lo contrario: es el permiso que la API le da a un frontend de otro origen para llamarla. Debe ser una lista explícita. Probé que el origen de Vite recibe permiso y que un origen cualquiera recibe 403. Y les recomiendo configurarlo en un solo lugar en vez de repartir arroba CrossOrigin por los controladores. Por último, el secreto que firma los tokens nunca va en el código: se lee de una variable de entorno.",
    "Veamos si quedó clara la decisión sobre CSRF.",
)))

slides.append(s("quiz", "Pregunta del bloque 2", {
    "TAG_LEFT": "Compruebo mi aprendizaje", "TITLE": "Pregunta del bloque 2", "TAG_RIGHT": "Configuración",
    "BADGE": "PREGUNTA 2",
    "QUESTION": "¿En cuál de estos casos es razonable desactivar la protección CSRF?",
    "COLS": "2",
    "OPTIONS": opts("C",
                    "En el login Thymeleaf con sesión, porque da errores 403",
                    "En cualquier proyecto, porque Spring la deja activa por error",
                    "En una API sin estado que recibe el JWT en la cabecera Authorization",
                    "Cuando CORS permite todos los orígenes"),
    "EXPLANATION_LABEL": "Por qué",
    "EXPLANATION": "CSRF abusa de credenciales que el navegador envía solo, como las cookies. Un token en la cabecera Authorization no viaja automáticamente, así que el ataque no aplica.",
}, notes(
    "Esta pregunta separa a quien copia configuración de quien la entiende. ¿Cuándo es razonable desactivar CSRF?",
    "La respuesta es la C: en una API sin estado que recibe el JWT en la cabecera Authorization. La A es la tentación más común: aparece un 403 en el formulario y se desactiva CSRF para que funcione, cuando lo correcto es incluir el token CSRF que Thymeleaf ya agrega a los formularios. La B es falsa: está activa a propósito. Y la D mezcla conceptos; además, un CORS abierto empeora la situación.",
    "Con la configuración clara, demos el paso a las APIs con JWT.",
)))

# ───────────────────────── Bloque 3 ─────────────────────────
slides.append(s("section", "APIs sin estado con JWT", {
    "PART_LABEL": "Bloque 03",
    "TITLE": "APIs sin estado con JWT",
    "SUBTITLE": "Del login con sesión a un token firmado que viaja en cada petición",
    "AGENDA": [{"label": "3.1", "text": "Sesión o token"}, {"label": "3.2", "text": "Anatomía de un JWT"},
               {"label": "3.3", "text": "Emitir y validar"}, {"label": "3.4", "text": "Evidencia"}],
}, notes(
    "Tercer bloque. Hasta la Unidad 3 el servidor generaba el HTML con Thymeleaf. En la industria es cada vez más común separar: el backend expone una API REST con JSON y un frontend independiente, en React, Angular o una app móvil, la consume.",
    "Ese cambio obliga a repensar cómo se recuerda quién inició sesión, y ahí aparece el JWT.",
)))

slides.append(s("comparison", "Sesión con cookie o token", {
    "TAG_LEFT": "Estrategias", "TITLE": "Sesión con cookie o token", "TAG_RIGHT": "3.1", "VS_LABEL": "VS",
    "LEFT_LABEL": "CON ESTADO", "LEFT_TITLE": "Sesión y cookie JSESSIONID",
    "LEFT_BODY": "El servidor guarda la sesión en memoria y el navegador envía la cookie en cada petición.",
    "LEFT_EXAMPLE": "Ideal para páginas Thymeleaf servidas por el mismo backend.",
    "RIGHT_LABEL": "SIN ESTADO", "RIGHT_TITLE": "Token JWT en la cabecera",
    "RIGHT_BODY": "El servidor no guarda nada: verifica la firma del token en cada petición.",
    "RIGHT_EXAMPLE": "Ideal para una API usada por React, móviles u otros servicios.",
    "LEFT_POINTS": [{"text": "Cerrar sesión es inmediato"}, {"text": "Requiere CSRF activo"}],
    "RIGHT_POINTS": [{"text": "Escala sin compartir sesiones"}, {"text": "Revocar exige tokens cortos"}],
    "RIGHT_TAGS": [{"text": "Bearer"}, {"text": "HS256"}],
}, notes(
    "Hay dos grandes estrategias. A la izquierda, la sesión clásica: el servidor guarda en memoria quién inició sesión y el navegador envía una cookie JSESSIONID. Es lo que hace el proyecto de U1, y sigue siendo una excelente opción para páginas Thymeleaf. Cerrar sesión es inmediato, pero obliga a mantener CSRF activo.",
    "A la derecha, el token. El servidor no guarda nada; el cliente envía un token firmado en cada petición y el servidor solo verifica la firma. Eso permite tener varios servidores sin compartir sesiones y sirve igual para una web, una app móvil u otro servicio.",
    "La desventaja del token es que no se puede anular antes de que expire sin infraestructura extra. Por eso se emiten con vida corta; en nuestra demo, quince minutos. Ninguna opción es mejor en abstracto: depende de quién consume el backend.",
    "Abramos un token para ver qué lleva adentro.",
)))

slides.append(s("anatomy", "Anatomía de un JWT", {
    "TAG_LEFT": "JWT", "TITLE": "Anatomía de un JWT", "TAG_RIGHT": "3.2",
    "SPEC_TITLE": "header.payload.firma",
    "FIELDS": [
        {"key": "alg", "value": "HS256: firma con clave secreta", "highlight": ""},
        {"key": "sub", "value": "admin@ipss.cl", "highlight": "hi"},
        {"key": "roles", "value": "[\"ADMIN\"]", "highlight": "hi"},
        {"key": "iat", "value": "Emitido: fecha en segundos", "highlight": ""},
        {"key": "exp", "value": "Expira: 15 minutos después", "highlight": "hi"},
        {"key": "firma", "value": "HMAC del header y el payload", "highlight": ""},
    ],
    "NOTES": [
        {"n": "1", "title": "Firmado, no cifrado", "text": "Cualquiera puede leer el payload en Base64."},
        {"n": "2", "title": "Nada sensible adentro", "text": "Ni contraseñas ni datos personales."},
        {"n": "3", "title": "Alterarlo lo invalida", "text": "Probado: firma modificada → 401."},
    ],
}, notes(
    "Un JWT son tres partes separadas por puntos: header, payload y firma. El header dice con qué algoritmo se firmó; en nuestra demo, HS256, una firma con clave secreta compartida.",
    "El payload contiene los claims. Sub es el sujeto, el email del usuario. Roles es un claim propio que agregamos nosotros. Iat es cuándo se emitió y exp cuándo expira. Y la firma es un código calculado con la clave secreta sobre las dos primeras partes.",
    "Lo más importante está abajo a la derecha: un JWT está firmado, no cifrado. Cualquiera que tenga el token puede decodificar el payload, por ejemplo en jwt.io. Por eso nunca se pone ahí una contraseña ni datos personales. Lo que la firma garantiza es que nadie lo puede modificar: si cambian un solo carácter, la verificación falla. Lo comprobé alterando la firma y la API respondió 401.",
    "Veamos cómo nuestro backend fabrica este token cuando alguien inicia sesión.",
)))

slides.append(s("code", "Emitir el token al iniciar sesión", {
    "TAG_LEFT": "Login", "TITLE": "Emitir el token al iniciar sesión", "TAG_RIGHT": "3.3",
    "SPLIT": "1fr 1.7fr",
    "LEAD": "POST /api/auth/login valida las credenciales y responde con el token y los roles.",
    "CALLOUT_LABEL": "Novedad de Security 7",
    "CALLOUT": "Al autenticar se agrega la autoridad FACTOR_PASSWORD. rolesDe() deja solo las ROLE_.",
    "FILENAME": "AuthController.java",
    "CODE": hl(S.LOGIN),
    "STEPS": [
        {"n": "1", "text": "<b>authenticate</b> usa el UserDetailsService y el hash."},
        {"n": "2", "text": "Los <b>claims</b> llevan sujeto, roles y expiración."},
        {"n": "3", "text": "<b>JwtEncoder</b> firma con HS256."},
    ],
}, notes(
    "Este es el endpoint de login. Recibe email y contraseña en JSON y se los pasa al AuthenticationManager. Ese manager usa el JpaUserDetailsService y el PasswordEncoder que ya escribimos. Si la contraseña no calza, lanza una excepción que termina en 401, sin que tengamos que programarlo.",
    "Si las credenciales son válidas, armamos los claims: el sujeto, la fecha de emisión, la expiración en quince minutos y la lista de roles. Luego el JwtEncoder firma con HS256 y devolvemos el token junto con los roles, para que el frontend sepa qué mostrar.",
    "Ahora, el recuadro de la izquierda tiene una historia. La primera vez que probé esto con Spring Security 7, la respuesta traía como roles USER y también FACTOR_PASSWORD. Es una novedad de la versión 7: al autenticar con contraseña, agrega una autoridad que registra qué factor se usó, como base para la autenticación de múltiples factores. Por eso el método rolesDe filtra solo las autoridades que empiezan con ROLE. Es un buen ejemplo de por qué hay que probar con la versión real y no confiar en un tutorial antiguo.",
    "Emitir el token es la mitad. La otra mitad es validarlo en cada petición.",
)))

slides.append(s("code-criteria", "Validar el token en cada petición", {
    "TAG_LEFT": "Validación", "TITLE": "Validar el token en cada petición", "TAG_RIGHT": "3.3",
    "KICKER": "oauth2ResourceServer usa estos dos beans",
    "CODE_TITLE": "SecurityConfig.java",
    "CODE": hl(S.JWT_VALIDA),
    "PANEL_TITLE": "Qué revisa Spring",
    "WHY_TITLE": "Por qué el convertidor",
    "WHY": "Por defecto Spring lee el claim scope y crea SCOPE_. Nuestro token trae roles, así que le indicamos el claim y el prefijo ROLE_ para que hasRole funcione.",
    "CRITERIA": [
        {"letter": "1", "name": "Firma válida", "meta": "Misma clave secreta que al emitir", "highlight": "hi"},
        {"letter": "2", "name": "No expirado", "meta": "Compara exp con la hora actual", "highlight": "hi"},
        {"letter": "3", "name": "Roles mapeados", "meta": "roles → ROLE_USER, ROLE_ADMIN", "highlight": ""},
        {"letter": "4", "name": "Dependencia", "meta": "starter-security-oauth2-resource-server", "highlight": ""},
    ],
}, notes(
    "Para validar usamos el soporte de servidor de recursos OAuth2 que trae Spring Security, aunque aquí no haya un proveedor externo. Necesita dos beans.",
    "El JwtDecoder recibe la misma clave secreta con que firmamos. En cada petición verifica la firma y también la expiración, sin que escribamos ese código. El segundo bean es un convertidor, y es el detalle que más proyectos olvida: por defecto Spring busca un claim llamado scope y crea autoridades con prefijo SCOPE. Nuestro token trae roles, así que le indicamos ese claim y el prefijo ROLE, y así hasRole funciona igual que con el login de formulario.",
    "Abajo a la derecha está la dependencia que hay que agregar. En Spring Boot 4 se llama spring-boot-starter-security-oauth2-resource-server, y es justamente lo que genera Initializr si eligen OAuth2 Resource Server.",
    "Todo esto suena bien en teoría. Veamos la evidencia de que funciona.",
)))

slides.append(s("table", "Lo que comprobamos con pruebas", {
    "TAG_LEFT": "Evidencia", "TITLE": "Lo que comprobamos con pruebas", "TAG_RIGHT": "3.4",
    "LEAD": "Ocho pruebas JUnit con MockMvc sobre la API de demostración: todas en verde.",
    "HEADERS": th("Caso", "Petición", "Esperado", "Resultado"),
    "ROWS": rows(
        ("<b>Sin token</b>", "GET /api/libros", "401 y WWW-Authenticate: Bearer", "✔"),
        ("<b>Contraseña incorrecta</b>", "POST /api/auth/login", "401", "✔"),
        ("<b>USER lee y borra</b>", "GET y DELETE con token de Ana", "200 y luego 403", "✔"),
        ("<b>ADMIN borra</b>", "DELETE /api/libros/2", "204", "✔"),
        ("<b>Token alterado</b>", "Firma modificada", "401", "✔"),
        ("<b>CORS</b>", "Origen no permitido", "403", "✔"),
    ),
    "NOTE_LABEL": "Además",
    "NOTE": "El hash guardado empieza con {bcrypt}$2a$10$ y no contiene la contraseña.",
}, notes(
    "Esta es la evidencia. Escribí ocho pruebas automáticas con JUnit y MockMvc sobre la API de la biblioteca, y todas pasan con Spring Boot 4.2 y Spring Security 7.2.",
    "Sin token, la API responde 401 y además indica en la cabecera WWW-Authenticate que espera un Bearer. Con contraseña incorrecta, 401. Ana, con rol USER, puede leer, pero al intentar borrar recibe 403. El administrador borra y recibe 204, sin contenido. Un token con la firma alterada recibe 401. Y un origen no permitido es rechazado por CORS.",
    "Esta tabla también es una invitación: estas mismas pruebas son una excelente evidencia para el proyecto. Probar la seguridad no es opcional. Es la única forma de saber que una regla hace lo que creemos.",
    "Cerremos el bloque con una pregunta sobre el JWT.",
)))

slides.append(s("quiz", "Pregunta del bloque 3", {
    "TAG_LEFT": "Compruebo mi aprendizaje", "TITLE": "Pregunta del bloque 3", "TAG_RIGHT": "JWT",
    "BADGE": "PREGUNTA 3",
    "QUESTION": "Un compañero propone guardar el RUT y la contraseña del usuario dentro del JWT «porque está firmado». ¿Qué le respondes?",
    "COLS": "2",
    "OPTIONS": opts("A",
                    "No: la firma impide modificarlo, pero cualquiera puede leer el payload",
                    "Sí: la firma HS256 cifra el contenido",
                    "Sí, siempre que el token expire en 15 minutos",
                    "No, porque el JWT no admite claims propios"),
    "EXPLANATION_LABEL": "Por qué",
    "EXPLANATION": "Un JWT firmado está codificado en Base64, no cifrado. La firma protege la integridad, no la confidencialidad. Claims propios como roles sí se permiten.",
}, notes(
    "Esta pregunta aparece en la vida real más de lo que creen. Un compañero quiere guardar el RUT y la contraseña dentro del token porque está firmado. ¿Qué le responden?",
    "La correcta es la A. La firma impide modificar el token, pero no impide leerlo: el payload está en Base64 y cualquiera lo decodifica. La B confunde firmar con cifrar, que es exactamente la confusión que queremos evitar. La C no arregla nada: quince minutos bastan para leer un dato. Y la D es falsa: nosotros mismos agregamos el claim roles.",
    "Con el backend listo y probado, crucemos al otro lado: el frontend.",
)))

# ───────────────────────── Bloque 4 ─────────────────────────
slides.append(s("section", "React consume la API segura", {
    "PART_LABEL": "Bloque 04",
    "TITLE": "React consume la API segura",
    "SUBTITLE": "Contexto de autenticación, interceptor de Axios y hooks propios",
    "AGENDA": [{"label": "4.1", "text": "El flujo completo"}, {"label": "4.2", "text": "Interceptor y contexto"},
               {"label": "4.3", "text": "Dónde guardar el token"}, {"label": "4.4", "text": "Hooks y rendimiento"}],
}, notes(
    "Cuarto bloque. En las unidades anteriores la vista era Thymeleaf, generada por el mismo servidor. Ahora la vista es una aplicación React que corre en el navegador y habla con la API por HTTP. Es el paso de JSP a SPA, de una aplicación de una sola página.",
    "Vamos a ver el flujo completo y luego las tres piezas de React que lo hacen posible. Todo esto también lo probé en un navegador real con Playwright contra la API.",
)))

slides.append(s("timeline", "El login de punta a punta", {
    "TAG_LEFT": "Full-stack", "TITLE": "El login de punta a punta", "TAG_RIGHT": "4.1",
    "LEAD": "Probado con Playwright: navegador → React (Vite, puerto 5173) → Spring (puerto 8080).",
    "COLS": "5",
    "STEPS": [
        {"n": "1", "phase": "React", "title": "Formulario", "desc": "Ana escribe email y contraseña.", "output": "login(email, pass)"},
        {"n": "2", "phase": "HTTP", "title": "POST /api/auth/login", "desc": "Axios envía JSON; CORS lo permite.", "output": "{ token, roles }"},
        {"n": "3", "phase": "React", "title": "AuthContext", "desc": "Guarda el token en memoria y el usuario en el estado.", "output": "usuario.roles"},
        {"n": "4", "phase": "HTTP", "title": "Interceptor", "desc": "Cada petición sale con Authorization: Bearer.", "output": "GET /api/libros"},
        {"n": "5", "phase": "Spring", "title": "Respuesta", "desc": "200 con datos, 401 a login, 403 avisa al usuario.", "output": "UI actualizada"},
    ],
}, notes(
    "Este es el recorrido completo. Ana escribe sus credenciales en un formulario React. La función login del contexto hace un POST con Axios a la API; como el origen de Vite está en la lista de CORS, el navegador lo permite. La API responde con el token y los roles.",
    "El contexto de autenticación guarda el token en memoria y el usuario en el estado de React, y con eso toda la aplicación sabe quién está conectado. Desde ese momento, un interceptor de Axios agrega la cabecera Authorization Bearer a cada petición, sin que cada componente tenga que acordarse.",
    "Y la respuesta de Spring se traduce en la interfaz: con 200 mostramos los datos; con 401 volvemos al login, y con 403 avisamos que no tiene permiso. En la prueba con Playwright, Ana vio sus dos libros sin botón de eliminar, y el administrador sí lo vio y pudo borrar.",
    "Veamos la pieza que hace el trabajo silencioso: el interceptor.",
)))

slides.append(s("code", "El interceptor de Axios", {
    "TAG_LEFT": "HTTP", "TITLE": "El interceptor de Axios", "TAG_RIGHT": "4.2",
    "SPLIT": "1fr 1.6fr",
    "LEAD": "Un solo punto que agrega el token a la salida y reacciona al 401 a la entrada.",
    "CALLOUT_LABEL": "Versión",
    "CALLOUT": "Axios 1.21 con React 19.3 y Vite 8.4, probado contra la API.",
    "FILENAME": "src/api.js",
    "CODE": hl(S.AXIOS),
    "STEPS": [
        {"n": "1", "text": "<b>axios.create</b> fija la URL base de la API."},
        {"n": "2", "text": "Interceptor de <b>petición</b>: agrega el Bearer."},
        {"n": "3", "text": "Interceptor de <b>respuesta</b>: un 401 cierra la sesión."},
    ],
}, notes(
    "Este archivo centraliza toda la comunicación con la API. Creamos una instancia de Axios con la URL base, así ningún componente escribe localhost 8080 a mano.",
    "El interceptor de petición corre antes de que salga cada llamada: si hay token, agrega la cabecera Authorization con el prefijo Bearer. El interceptor de respuesta corre cuando vuelve: si la API responde 401, porque el token expiró o fue alterado, borra el token y emite un evento para que la aplicación vuelva al login.",
    "Noten la primera línea: el token vive en una variable en memoria, no en localStorage. Vamos a discutir esa decisión en dos diapositivas más, porque es la que más cambia respecto de lo que se ve en muchos tutoriales.",
    "Primero veamos quién llama a setToken: el contexto de autenticación.",
)))

slides.append(s("code-criteria", "Contexto de autenticación en React 19", {
    "TAG_LEFT": "Estado global", "TITLE": "Contexto de autenticación en React 19", "TAG_RIGHT": "4.2",
    "KICKER": "Context API para el usuario conectado",
    "CODE_TITLE": "src/AuthContext.jsx",
    "CODE": hl(S.AUTH_CTX),
    "PANEL_TITLE": "Claves",
    "WHY_TITLE": "¿Y Redux o Zustand?",
    "WHY": "Para un dato global que cambia poco, como el usuario conectado, Context basta. Una librería de estado conviene cuando muchos componentes actualizan datos compartidos con frecuencia.",
    "CRITERIA": [
        {"letter": "1", "name": "login() llama a la API", "meta": "Guarda token y usuario", "highlight": "hi"},
        {"letter": "2", "name": "&lt;AuthContext value&gt;", "meta": "React 19: el contexto es el proveedor", "highlight": ""},
        {"letter": "3", "name": "use(AuthContext)", "meta": "Lectura del contexto en React 19", "highlight": ""},
        {"letter": "4", "name": "Roles para la interfaz", "meta": "Muestra u oculta acciones", "highlight": "hi"},
    ],
}, notes(
    "El contexto de autenticación resuelve un problema clásico de React: varios componentes necesitan saber quién está conectado, y pasar ese dato de padre a hijo por props se vuelve inmanejable.",
    "El proveedor tiene el estado usuario y dos funciones. Login llama a la API, guarda el token con setToken y deja en el estado el email y los roles. Logout limpia ambos. Fíjense en dos detalles de React 19: el propio contexto se usa como proveedor, sin escribir punto Provider, y para leerlo usamos la función use. Las dos formas antiguas siguen funcionando, pero estas son las actuales.",
    "Sobre la pregunta de siempre, ¿uso Redux o Zustand?: para un dato que cambia poco, como el usuario conectado, Context es suficiente. Una librería de estado vale la pena cuando muchos componentes modifican datos compartidos con frecuencia, como un carrito o un editor.",
    "Y ahora sí, la discusión pendiente: dónde guardar el token.",
)))

slides.append(s("dodont", "Dónde guardar el token", {
    "TAG_LEFT": "Seguridad en el cliente", "TITLE": "Dónde guardar el token", "TAG_RIGHT": "4.3",
    "BAD_TITLE": "localStorage",
    "BAD_SNIPPET": esc(S.TOKEN_BAD),
    "GOOD_TITLE": "En memoria",
    "GOOD_SNIPPET": esc(S.TOKEN_GOOD),
    "WHY_LABEL": "Por qué",
    "WHY": "Ningún almacenamiento en JavaScript resiste un XSS, pero en memoria el token no sobrevive a la pestaña. En producción se suma un refresh token en cookie HttpOnly, que JavaScript no puede leer.",
    "BAD_POINTS": [{"text": "Persiste aunque se cierre la pestaña"}, {"text": "Cualquier script lo lee"}],
    "GOOD_POINTS": [{"text": "Probado: localStorage queda vacío"}, {"text": "Recargar pide login de nuevo"}],
}, notes(
    "Muchos tutoriales guardan el token en localStorage, y el material original de esta unidad también lo hacía. El problema está a la izquierda: localStorage es accesible para cualquier script de la página. Si el sitio sufre un ataque XSS, por ejemplo por una librería comprometida, basta una línea para enviar el token a otro servidor. Y como persiste, sirve incluso después de cerrar la pestaña.",
    "La alternativa es guardarlo en memoria, en una variable del módulo, como hicimos. En la prueba con Playwright verifiqué que localStorage quedó vacío y que, al recargar la página, la aplicación vuelve a pedir el login.",
    "Seamos honestos: ningún lugar en JavaScript es inmune a un XSS. La memoria reduce la ventana de exposición. En producción, el patrón completo agrega un refresh token en una cookie HttpOnly, que JavaScript no puede leer, para renovar el token sin pedir la contraseña. Ese es un buen tema para profundizar después del curso.",
    "Pasemos a la pieza que trae los datos: un hook propio.",
)))

slides.append(s("code", "Un hook propio para los libros", {
    "TAG_LEFT": "Hooks", "TITLE": "Un hook propio para los libros", "TAG_RIGHT": "4.4",
    "SPLIT": "1fr 1.7fr",
    "LEAD": "useLibros encapsula carga, error y eliminación para que el componente solo dibuje.",
    "CALLOUT_LABEL": "Reglas de los hooks",
    "CALLOUT": "Llamarlos siempre en el nivel superior del componente, nunca dentro de un if o un bucle.",
    "FILENAME": "src/useLibros.js",
    "CODE": hl(S.USE_LIBROS),
    "STEPS": [
        {"n": "1", "text": "Tres estados: <b>datos, carga y error</b>."},
        {"n": "2", "text": "<b>AbortController</b> cancela si el componente se desmonta."},
        {"n": "3", "text": "<b>eliminar</b> pasa por el interceptor: un USER recibe 403."},
    ],
}, notes(
    "Un hook propio es una función que empieza con use y agrupa lógica con estado para reutilizarla. useLibros esconde todo lo relacionado con traer y borrar libros, y el componente solo se preocupa de dibujar.",
    "Tiene tres estados: los datos, si está cargando y si hubo error. El useEffect hace la petición con la instancia api, así que el token se agrega solo. El AbortController es un detalle profesional: si el componente desaparece antes de que llegue la respuesta, la petición se cancela. En desarrollo, el modo estricto de React monta los efectos dos veces justamente para detectar este tipo de problemas.",
    "La función eliminar también pasa por el interceptor. En la interfaz, Ana no ve el botón de eliminar, pero lo importante es que, si alguien llama a la API directamente con su token, Spring responde 403. Lo probé desde el navegador. Y recuerden la regla de los hooks: siempre en el nivel superior, nunca dentro de un if.",
    "Antes de cerrar el bloque, una palabra sobre rendimiento.",
)))

slides.append(s("concept-cards", "Rendimiento: medir antes de memorizar", {
    "TAG_LEFT": "Rendimiento", "TITLE": "Rendimiento: medir antes de memorizar", "TAG_RIGHT": "4.4", "COLS": "4",
    "CARDS": [
        {"badge": "MEDIR", "title": "React DevTools", "body": "El Profiler muestra qué componentes se vuelven a dibujar y cuánto tardan.", "note_label": "Primero", "note": "Sin medición no hay problema"},
        {"badge": "COMPONENTE", "title": "React.memo", "body": "Evita redibujar un hijo si sus props no cambiaron.", "note_label": "Úsalo en", "note": "Listas grandes"},
        {"badge": "VALOR", "title": "useMemo y useCallback", "body": "Guardan un cálculo o una función entre renders.", "note_label": "Úsalo en", "note": "Cálculos costosos"},
        {"badge": "AUTOMÁTICO", "title": "React Compiler", "body": "Herramienta de compilación que aplica esta memoización por sí sola.", "note_label": "Estado", "note": "Versión estable desde 2025"},
    ],
}, notes(
    "El material original dedicaba varias diapositivas a re-renders, React.memo, useMemo y useCallback. Los resumo aquí con una idea central: primero medir, después optimizar.",
    "La herramienta para medir es el Profiler de React DevTools, que muestra qué componentes se redibujan y cuánto tardan. Si encuentran un problema real, React.memo evita redibujar un componente cuyas props no cambiaron, y useMemo y useCallback guardan un valor o una función entre renders.",
    "La tarjeta de la derecha es la novedad: React Compiler, que tiene versión estable desde 2025, analiza el código al compilar y aplica esa memoización automáticamente. En proyectos nuevos reduce mucho la necesidad de escribir useMemo a mano. Y para una lista de diez libros, como la nuestra, nada de esto hace falta.",
    "Cerremos el bloque con una pregunta que une el frontend con el backend.",
)))

slides.append(s("quiz", "Pregunta del bloque 4", {
    "TAG_LEFT": "Compruebo mi aprendizaje", "TITLE": "Pregunta del bloque 4", "TAG_RIGHT": "Full-stack",
    "BADGE": "PREGUNTA 4",
    "QUESTION": "La interfaz oculta el botón «Eliminar» a los usuarios con rol USER. ¿Qué afirmación es correcta?",
    "COLS": "2",
    "OPTIONS": opts("D",
                    "Basta con ocultarlo: sin botón no hay forma de borrar",
                    "Hay que guardar los roles en localStorage para validarlos",
                    "La regla de Spring sobra si React ya filtra por rol",
                    "Ocultarlo mejora la experiencia, pero quien protege es la regla del servidor"),
    "EXPLANATION_LABEL": "Por qué",
    "EXPLANATION": "Cualquiera puede llamar a la API sin la interfaz, con curl o desde la consola. En la prueba, el DELETE directo con el token de Ana recibió 403.",
}, notes(
    "Esta pregunta resume la unidad completa. La interfaz oculta el botón de eliminar a los usuarios con rol USER. ¿Qué afirmación es correcta?",
    "La respuesta es la D. Ocultar el botón es una buena experiencia de usuario, pero no es seguridad: cualquiera puede llamar a la API con curl, Postman o la consola del navegador. Por eso la regla del servidor es la que manda, y lo comprobamos: el DELETE directo con el token de Ana recibió 403. La A y la C son la misma ilusión, y la B empeora las cosas, porque lo que está en el navegador lo puede modificar el usuario.",
    "La frase para llevarse es: el frontend decide qué mostrar, el backend decide qué permitir. Con eso, pasemos al laboratorio.",
)))

# ───────────────────────── Bloque 5 ─────────────────────────
slides.append(s("section", "Laboratorio y proyección", {
    "PART_LABEL": "Bloques 05 y 06",
    "TITLE": "Laboratorio y proyección",
    "SUBTITLE": "Asegurar la biblioteca de punta a punta y mirar hacia adelante",
    "AGENDA": [{"label": "5.1", "text": "Laboratorio"}, {"label": "6.1", "text": "Amenazas cubiertas"},
               {"label": "6.2", "text": "Ruta para seguir"}, {"label": "6.3", "text": "Recursos"}],
}, notes(
    "Llegamos a la parte práctica. Van a asegurar su propio Sistema de Biblioteca con lo que vimos, y después cerramos mirando qué amenazas quedan cubiertas y hacia dónde seguir.",
)))

slides.append(s("activity", "Laboratorio: biblioteca segura", {
    "TAG_LEFT": "Práctica", "TITLE": "Laboratorio: biblioteca segura", "TAG_RIGHT": "5.1",
    "ICON": "🔐",
    "ACTIVITY_NAME": "Asegurar el Sistema de Biblioteca con Spring Security 7 y consumirlo desde React",
    "INSTRUCTIONS": "Partan de su proyecto de la Unidad 3 o de uno nuevo en start.spring.io con Spring Boot 4.2, Web, Security, OAuth2 Resource Server, Data JPA y H2.",
    "COLS": "3",
    "META": [{"label": "Parejas"}, {"label": "90 minutos"}, {"label": "Java 21 o superior"}],
    "CASES": [
        {"num": "01", "title": "API segura", "desc": "Usuarios en JPA con hash BCrypt, login que emite JWT y reglas por rol.", "challenge_label": "Evidencia", "challenge": "Hash {bcrypt} en H2 y token decodificado en jwt.io."},
        {"num": "02", "title": "Pruebas", "desc": "MockMvc para 401 sin token, 403 de USER al borrar y 204 de ADMIN.", "challenge_label": "Evidencia", "challenge": "Captura de las pruebas en verde."},
        {"num": "03", "title": "Frontend React", "desc": "Vite, AuthContext, interceptor de Axios y useLibros con botón por rol.", "challenge_label": "Evidencia", "challenge": "Login de USER y de ADMIN en video corto."},
    ],
}, notes(
    "El laboratorio tiene tres partes y se trabaja en parejas. Pueden partir de su proyecto de la Unidad 3 o crear uno nuevo en start.spring.io con las dependencias de la diapositiva.",
    "Primero, la API segura: usuarios guardados con hash, un login que emite el JWT y reglas por rol. La evidencia es ver el hash con prefijo bcrypt en la consola de H2 y el token decodificado en jwt.io, donde además van a comprobar que el payload se lee sin la clave.",
    "Segundo, las pruebas con MockMvc para los tres casos clave: sin token, USER que intenta borrar y ADMIN que borra. Tercero, el frontend React con el contexto, el interceptor y el hook. Un consejo práctico: si el navegador muestra un error de CORS, revisen primero que el origen de Vite esté en la lista; casi siempre es eso.",
    "Mientras trabajan, piensen en qué amenazas están cerrando con cada pieza. Es lo que veremos a continuación.",
)))

slides.append(s("feature-matrix", "Qué amenaza cubre cada pieza", {
    "TAG_LEFT": "OWASP Top 10 2025", "TITLE": "Qué amenaza cubre cada pieza", "TAG_RIGHT": "6.1",
    "LEAD": "Cada decisión de la unidad responde a un riesgo de la lista OWASP Top 10 2025.",
    "HEADERS": th("Riesgo OWASP", "Ejemplo", "Defensa en la unidad"),
    "ROWS": rows(
        ("<b>A01 Broken Access Control</b>", "USER borra libros", "hasRole y anyRequest().authenticated()"),
        ("<b>A02 Security Misconfiguration</b>", "CORS con asterisco, secreto en el código", "Orígenes explícitos y variable de entorno"),
        ("<b>A04 Cryptographic Failures</b>", "Contraseñas legibles en la BD", "Hash {bcrypt} delegante"),
        ("<b>A05 Injection</b>", "XSS que roba el token", "JSX escapa el texto; token en memoria"),
        ("<b>A07 Authentication Failures</b>", "Token falsificado o eterno", "Firma HS256 y exp de 15 minutos"),
    ),
    "NOTE_LABEL": "Pendiente",
    "NOTE": "No cubrimos límite de intentos de login ni registro de auditoría: son el siguiente paso.",
}, notes(
    "OWASP es una fundación que publica la lista de los riesgos más críticos en aplicaciones web. Esta tabla conecta cada decisión de la unidad con un riesgo de la edición 2025.",
    "El riesgo número uno sigue siendo el control de acceso roto, y lo enfrentamos con las reglas por rol y con denegar por defecto. La configuración insegura, como un CORS con asterisco o un secreto en el repositorio, la cerramos con orígenes explícitos y variables de entorno. Las fallas criptográficas, como contraseñas legibles, con el hash BCrypt. El XSS, que en 2025 está dentro de inyección, lo mitiga React al escapar el texto del JSX, y además el token vive en memoria. Y las fallas de autenticación, con la firma y la expiración del token.",
    "La nota de abajo es igual de importante: no cubrimos todo. Falta limitar los intentos de login, para frenar ataques de fuerza bruta, y registrar los eventos de seguridad. Decir con claridad qué falta también es parte de un trabajo profesional.",
    "Justamente eso nos lleva a la ruta para seguir aprendiendo.",
)))

slides.append(s("roadmap", "Ruta para seguir aprendiendo", {
    "TAG_LEFT": "Proyección", "TITLE": "Ruta para seguir aprendiendo", "TAG_RIGHT": "6.2",
    "LEAD": "Lo que viene después de esta unidad, ordenado por prioridad.",
    "COLS": "3",
    "LANES": [
        {"phase": "Ahora", "when": "Sobre este mismo proyecto", "color": "var(--a1)", "items": rd(
            ("st-now", "Seguridad", "Refresh token", "Cookie HttpOnly para renovar sin contraseña."),
            ("st-now", "Seguridad", "Límite de intentos", "Frenar la fuerza bruta en /login."))},
        {"phase": "Siguiente", "when": "Estándares de la industria", "color": "var(--a2)", "items": rd(
            ("st-next", "Identidad", "OAuth2 y OpenID Connect", "Login con Google o Keycloak."),
            ("st-next", "Seguridad", "Factores múltiples", "Soporte nuevo de Spring Security 7."))},
        {"phase": "Después", "when": "Llevarlo a producción", "color": "var(--a3)", "items": rd(
            ("st-later", "Frontend", "TypeScript", "Tipos para la API y los DTO."),
            ("st-later", "Despliegue", "Docker y HTTPS", "API y frontend en contenedores."))},
    ],
}, notes(
    "Esta es la ruta que les recomiendo, en tres etapas. Ahora, sobre este mismo proyecto: agregar un refresh token en cookie HttpOnly para que la sesión se renueve sin pedir la contraseña, y limitar los intentos de login, que es justo lo que quedó pendiente en la tabla anterior.",
    "Después, los estándares de la industria. OAuth2 y OpenID Connect son la base del botón iniciar sesión con Google, y de servidores de identidad como Keycloak. Y la autenticación de múltiples factores, que Spring Security 7 empezó a soportar de forma nativa; esa autoridad FACTOR_PASSWORD que vimos es la primera pieza.",
    "Y para llevarlo a producción: TypeScript en el frontend, para que los tipos de la API se revisen al compilar, y Docker con HTTPS para desplegar ambas partes. Ninguna de estas etapas requiere cambiar lo aprendido hoy; todas se construyen encima.",
    "Les dejo los recursos para cada una.",
)))

slides.append(s("resources", "Para seguir aprendiendo", {
    "TAG_LEFT": "Material", "TITLE": "Para seguir aprendiendo", "TAG_RIGHT": U,
    "LIST_TITLE": "Documentación oficial",
    "QR_LABEL": "Spring Security",
    "QR_DATA": "https%3A%2F%2Fdocs.spring.io%2Fspring-security%2Freference%2F",
    "QR_ALT": "Código QR a la documentación de referencia de Spring Security",
    "QR_CAPTION": "Referencia de Spring Security",
    "NEXT_LABEL": "Foro de la unidad",
    "NEXT": "¿Qué guardarías en el JWT de tu proyecto y qué dejarías fuera? Justifica con lo visto.",
    "RESOURCES": [
        {"icon": "inrunzby", "title": "Spring Security", "desc": "Arquitectura, JWT y guía de migración a la versión 7.", "url": "docs.spring.io/spring-security/reference"},
        {"icon": "msoeawqm", "title": "Spring Boot 4.2", "desc": "Capítulo de seguridad y nuevos starters.", "url": "docs.spring.io/spring-boot/reference"},
        {"icon": "qhgmphtg", "title": "React", "desc": "Context, use y reglas de los hooks.", "url": "react.dev/reference/react"},
        {"icon": "wxnxiano", "title": "OWASP Top 10", "desc": "Los riesgos web más críticos, edición 2025.", "url": "owasp.org/Top10/2025"},
    ],
}, notes(
    "Estos son los recursos oficiales. La referencia de Spring Security, a la que lleva el código QR, explica la arquitectura que vimos y tiene una guía de migración a la versión 7, muy útil si actualizan el proyecto de la Unidad 1. La documentación de Spring Boot 4.2 tiene su capítulo de seguridad. La de React explica Context, la función use y las reglas de los hooks. Y la lista OWASP Top 10 2025 vale la pena leerla completa al menos una vez.",
    "Para el foro les dejo una pregunta que obliga a aplicar lo visto: ¿qué guardarían en el JWT de su proyecto y qué dejarían fuera? Justifiquen con lo que vimos sobre firma y cifrado.",
    "Vamos al cierre.",
)))

slides.append(s("closing", "Lo que te llevas", {
    "TAG_LEFT": "Cierre", "TITLE": "Lo que te llevas", "TAG_RIGHT": U, "ICON": "lupuorrc",
    "HERO_TITLE": "El frontend decide qué mostrar; el backend, qué permitir",
    "HERO_TEXT": "Spring Security protege cada petición antes del controlador, y las pruebas demuestran que lo hace.",
    "LEFT_PANEL_TITLE": "Ideas clave", "RIGHT_PANEL_TITLE": "Próximos pasos",
    "NEXT_LABEL": "Reflexión",
    "NEXT": "¿Qué ruta de tu proyecto quedaría expuesta si mañana olvidas una regla?",
    "TAKEAWAYS": [
        {"n": "1", "text": "<b>401</b> es identidad; <b>403</b> es permiso."},
        {"n": "2", "text": "Solo se guarda el <b>hash</b> de la contraseña."},
        {"n": "3", "text": "Un JWT está <b>firmado, no cifrado</b>."},
        {"n": "4", "text": "El token se envía con un <b>interceptor</b>."},
    ],
    "NEXT_STEPS": [
        {"n": "1", "text": "Actualiza el proyecto de U1 a Boot 4.2."},
        {"n": "2", "text": "Escribe las pruebas de 401, 403 y 204."},
        {"n": "3", "text": "Conecta el frontend React con Axios."},
    ],
}, notes(
    "Cerramos con la idea que resume la unidad: el frontend decide qué mostrar y el backend decide qué permitir. Spring Security protege cada petición en la cadena de filtros, antes de que llegue al controlador, y las pruebas son la forma de demostrar que lo hace.",
    "Llévense cuatro ideas. 401 es un problema de identidad y 403 de permisos. De la contraseña solo se guarda el hash. Un JWT está firmado, no cifrado. Y el token se envía desde un único interceptor, no componente por componente.",
    "Como próximos pasos: actualicen el proyecto de la Unidad 1 a Spring Boot 4.2 con la tabla que vimos, escriban las tres pruebas de seguridad y conecten el frontend.",
    "Y los dejo con una reflexión: si mañana alguien de su equipo agrega una ruta nueva y olvida la regla, ¿qué quedaría expuesto? Si respondieron que nada, porque todo lo no listado exige autenticación, entendieron la unidad. Muchas gracias.",
)))

plan = {"pack": "botanic_forest", "title": "Unidad 4 — Seguridad y aplicaciones full-stack", "slides": slides}
assert 20 <= len(slides) <= 40, len(slides)
for sl in slides:
    assert len(sl["title"].split()) <= 8, sl["title"]
out = UNIDAD / "visual_plan.json"
out.write_text(json.dumps(plan, ensure_ascii=False, indent=2), encoding="utf-8")
print("ok", len(slides), "diapositivas ->", out)
