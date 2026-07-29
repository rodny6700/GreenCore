"""
GreenCore - Aplicación de escritorio para monitorear una planta
usando un dispositivo SIU (ESP32) como fuente de sensores.
"""
import hashlib
import json
import os

import customtkinter as ctk

# Configuración general
DEVICE_NAME = "SIU"
BG_COLOR = ("#EBEBEB", "#242424")
ACCENT_COLOR = ("#3E8E5A", "#4CAF6E")
ACCENT_HOVER = ("#347A4C", "#3F9860")
USERS_FILE = "users.json"
SESSION_FILE = "session.json"

SENSORS = [
    ("Temperatura", "°C"),
    ("Humedad de la tierra", "%"),
    ("Calidad del aire", "ppm"),
    ("Nivel de líquido", "%"),
    ("Luz", "lux"),
]

# Variable global para almacenar el email del usuario logueado
current_user_email = None


# Funciones de utilidad
def hash_password(password):
    return hashlib.sha256(password.encode()).hexdigest()


def load_users():
    if not os.path.exists(USERS_FILE):
        return {}

    with open(USERS_FILE, "r", encoding="utf-8") as f:
        return json.load(f)


def save_users(users):
    with open(USERS_FILE, "w", encoding="utf-8") as f:
        json.dump(users, f, indent=4)


def save_session(email):
    with open(SESSION_FILE, "w", encoding="utf-8") as f:
        json.dump({"email": email}, f)


def load_session():
    if not os.path.exists(SESSION_FILE):
        return None

    with open(SESSION_FILE, "r", encoding="utf-8") as f:
        return json.load(f).get("email")


def logout():
    global current_user_email
    if os.path.exists(SESSION_FILE):
        os.remove(SESSION_FILE)
    current_user_email = None


def create_default_user():
    users = load_users()

    if "hackatonevaluador@gmail.com" not in users:
        users["hackatonevaluador@gmail.com"] = {
            "name": "EvaluadorHACKATHON2026",
            "password_hash": hash_password("HACKATHON12n")
        }
        save_users(users)


# Ventana principal
ctk.set_appearance_mode("light")

create_default_user()

app = ctk.CTk()
app.title("GreenCore")
app.geometry("960x640")
app.configure(fg_color=BG_COLOR)

# Encabezado

def build_header():
    header = ctk.CTkFrame(app, fg_color="transparent")
    header.pack(fill="x", padx=24, pady=(20, 10))

    ctk.CTkLabel(
        header, text="GreenCore", font=("Segoe UI", 22, "bold")
    ).pack(side="left")

    ctk.CTkLabel(
        header,
        text="Monitor de tu planta",
        font=("Segoe UI", 15),
        text_color="gray",
    ).pack(side="left", padx=(12, 0))


# Pestaña: Datos de la planta
def build_plant_data_tab(tab):
    banner = ctk.CTkFrame(tab, corner_radius=12)
    banner.pack(fill="x", padx=8, pady=8)

    ctk.CTkLabel(
        banner, text="Dispositivo no conectado", font=("Segoe UI", 14, "bold")
    ).pack(side="left", padx=16, pady=12)

    ctk.CTkLabel(
        banner,
        text=f"Conecta tu {DEVICE_NAME} para empezar a ver los datos en tiempo real.",
        font=("Segoe UI", 13),
        text_color="gray",
    ).pack(side="left", padx=(0, 16), pady=12)

    grid_frame = ctk.CTkFrame(tab, fg_color="transparent")
    grid_frame.pack(fill="both", expand=True, padx=8, pady=(0, 8))

    columns = 3
    for index, (name, unit) in enumerate(SENSORS):
        row, col = divmod(index, columns)
        grid_frame.grid_columnconfigure(col, weight=1)
        grid_frame.grid_rowconfigure(row, weight=1)

        card = ctk.CTkFrame(grid_frame, corner_radius=12)
        card.grid(row=row, column=col, padx=8, pady=8, sticky="nsew")

        ctk.CTkLabel(
            card, text=name, font=("Segoe UI", 14, "bold")
        ).pack(anchor="w", padx=16, pady=(14, 4))

        ctk.CTkLabel(
            card, text=f"-- {unit}", font=("Segoe UI", 22), text_color="gray"
        ).pack(anchor="w", padx=16, pady=(0, 14))



# Pestaña: Cuenta (login + registro + perfil)

def build_account_tab(tab):
    # Frame principal que contendrá login, registro o perfil
    main_frame = ctk.CTkFrame(tab, fg_color="transparent")
    main_frame.place(relx=0.5, rely=0.5, anchor="center")

    #Login Frame
    login_frame = ctk.CTkFrame(main_frame, fg_color="transparent")
    
    # Register Frame
    register_frame = ctk.CTkFrame(main_frame, fg_color="transparent")
    
    #Profile Frame
    profile_frame = ctk.CTkFrame(main_frame, fg_color="transparent")

    def show_login():
        register_frame.pack_forget()
        profile_frame.pack_forget()
        login_frame.pack(padx=40, pady=28)

    def show_register():
        login_frame.pack_forget()
        profile_frame.pack_forget()
        register_frame.pack(padx=40, pady=28)

    def show_profile():
        login_frame.pack_forget()
        register_frame.pack_forget()
        profile_frame.pack(padx=40, pady=28)
        update_profile_info()

    def update_profile_info():
        """Actualiza la información del perfil del usuario"""
        if current_user_email:
            users = load_users()
            user_data = users.get(current_user_email)
            if user_data:
                profile_name_label.configure(text=user_data["name"])
                profile_email_label.configure(text=current_user_email)

    def logout_user():
        logout()
        show_login()
        # Limpiar campos de login
        email_entry.delete(0, "end")
        password_entry.delete(0, "end")
        login_message.configure(text="")

    #Construir Login
    ctk.CTkLabel(
        login_frame, text="Inicia sesión", font=("Segoe UI", 20, "bold")
    ).pack(pady=(0, 18))

    email_entry = ctk.CTkEntry(
        login_frame, placeholder_text="Correo electrónico", width=260, height=45
    )
    email_entry.pack(pady=8)

    password_entry = ctk.CTkEntry(
        login_frame, placeholder_text="Contraseña", show="•", width=260, height=45
    )
    password_entry.pack(pady=8)

    login_message = ctk.CTkLabel(login_frame, text="")
    login_message.pack()

    show_password_var = ctk.BooleanVar(value=False)

    def toggle_password():
        if show_password_var.get():
            password_entry.configure(show="")
        else:
            password_entry.configure(show="•")

    def login_user():
        global current_user_email
        email = email_entry.get().lower().strip()
        password = password_entry.get()

        users = load_users()

        if email not in users:
            login_message.configure(
                text="Correo no registrado",
                text_color="red"
            )
            return

        if users[email]["password_hash"] != hash_password(password):
            login_message.configure(
                text="Contraseña incorrecta",
                text_color="red"
            )
            return

        #Guardar sesión y mostrar perfil
        current_user_email = email
        save_session(email)
        login_message.configure(
            text=f"¡Bienvenido {users[email]['name']}!",
            text_color="green"
        )
        #Mostrar perfil después de 1 segundo
        app.after(1000, show_profile)

    ctk.CTkCheckBox(
        login_frame,
        text="Mostrar contraseña",
        variable=show_password_var,
        font=("Segoe UI", 12),
        command=toggle_password,
    ).pack(pady=(0, 8), anchor="w")

    ctk.CTkButton(
        login_frame,
        text="Iniciar sesión",
        height=45,
        font=("Segoe UI", 15, "bold"),
        fg_color=ACCENT_COLOR,
        hover_color=ACCENT_HOVER,
        command=login_user,
    ).pack(pady=(16, 12))

    ctk.CTkButton(
        login_frame,
        text="¿No tienes cuenta? Regístrate",
        fg_color="transparent",
        hover=False,
        text_color=ACCENT_COLOR,
        font=("Segoe UI", 12),
        command=show_register,
    ).pack(pady=(0, 20))

    #Construir Registro
    ctk.CTkLabel(
        register_frame, text="Crear cuenta", font=("Segoe UI", 20, "bold")
    ).pack(pady=(0, 18))

    name_entry = ctk.CTkEntry(
        register_frame, placeholder_text="Nombre completo", width=260, height=45
    )
    name_entry.pack(pady=8)

    register_email_entry = ctk.CTkEntry(
        register_frame, placeholder_text="Correo electrónico", width=260, height=45
    )
    register_email_entry.pack(pady=8)

    register_password_entry = ctk.CTkEntry(
        register_frame, placeholder_text="Contraseña", show="•", width=260, height=45
    )
    register_password_entry.pack(pady=8)

    confirm_password_entry = ctk.CTkEntry(
        register_frame,
        placeholder_text="Confirmar contraseña",
        show="•",
        width=260,
        height=45,
    )
    confirm_password_entry.pack(pady=8)

    register_message = ctk.CTkLabel(register_frame, text="", font=("Segoe UI", 12))
    register_message.pack(pady=(0, 16))

    def register_user():
        name = name_entry.get().strip()
        email = register_email_entry.get().strip().lower()
        password = register_password_entry.get()
        confirm = confirm_password_entry.get()

        if not name or not email or not password:
            register_message.configure(text="Completa todos los campos.", text_color="red")
            return

        if password != confirm:
            register_message.configure(text="Las contraseñas no coinciden.", text_color="red")
            return

        users = load_users()
        if email in users:
            register_message.configure(text="Ese correo ya está registrado.", text_color="red")
            return

        users[email] = {"name": name, "password_hash": hash_password(password)}
        save_users(users)
        register_message.configure(text="¡Cuenta creada con éxito!", text_color=ACCENT_COLOR)
        # Limpiar campos después de 1.5 segundos y volver al login
        app.after(1500, lambda: clear_register_and_show_login())

    def clear_register_and_show_login():
        name_entry.delete(0, "end")
        register_email_entry.delete(0, "end")
        register_password_entry.delete(0, "end")
        confirm_password_entry.delete(0, "end")
        register_message.configure(text="")
        show_login()

    ctk.CTkButton(
        register_frame,
        text="Registrarme",
        height=45,
        font=("Segoe UI", 15, "bold"),
        fg_color=ACCENT_COLOR,
        hover_color=ACCENT_HOVER,
        command=register_user,
    ).pack(pady=(0, 12))

    ctk.CTkButton(
        register_frame,
        text="¿Ya tienes cuenta? Inicia sesión",
        fg_color="transparent",
        hover=False,
        text_color=ACCENT_COLOR,
        font=("Segoe UI", 12),
        command=show_login,
    ).pack(pady=(0, 20))

    #Construir Perfil
    # Avatar/icono de perfil
    profile_icon = ctk.CTkLabel(
        profile_frame, 
        text="👤", 
        font=("Segoe UI", 60)
    )
    profile_icon.pack(pady=(0, 10))

    profile_name_label = ctk.CTkLabel(
        profile_frame, 
        text="", 
        font=("Segoe UI", 24, "bold")
    )
    profile_name_label.pack(pady=(0, 5))

    profile_email_label = ctk.CTkLabel(
        profile_frame, 
        text="", 
        font=("Segoe UI", 14),
        text_color="gray"
    )
    profile_email_label.pack(pady=(0, 15))

    # Línea separadora
    ctk.CTkFrame(
        profile_frame, 
        height=2, 
        width=200, 
        fg_color=ACCENT_COLOR
    ).pack(pady=(0, 15))

    #Información adicional
    info_frame = ctk.CTkFrame(profile_frame, fg_color="transparent")
    info_frame.pack(pady=(0, 20))

    ctk.CTkLabel(
        info_frame, 
        text="✅ Sesión activa", 
        font=("Segoe UI", 13),
        text_color="green"
    ).pack()

    ctk.CTkLabel(
        info_frame, 
        text="🌱 GreenCore - Monitoreo de plantas", 
        font=("Segoe UI", 12),
        text_color="gray"
    ).pack(pady=(5, 0))

    #Botón de cerrar sesión
    ctk.CTkButton(
        profile_frame,
        text="Cerrar sesión",
        height=40,
        font=("Segoe UI", 14, "bold"),
        fg_color="#D32F2F",
        hover_color="#B71C1C",
        command=logout_user,
    ).pack(pady=(10, 0))

    #Verificar sesión al iniciar
    def check_session():
        global current_user_email
        session_email = load_session()
        if session_email:
            users = load_users()
            if session_email in users:
                current_user_email = session_email
                show_profile()
            else:
                show_login()
        else:
            show_login()

    # Inicializar la pestaña
    check_session()


# Pestaña: Opciones (modo claro/oscuro)

def build_settings_tab(tab):
    section = ctk.CTkFrame(tab, corner_radius=12)
    section.pack(fill="x", padx=8, pady=8)

    ctk.CTkLabel(
        section, text="Apariencia", font=("Segoe UI", 14, "bold")
    ).pack(anchor="w", padx=16, pady=(16, 4))

    dark_mode_var = ctk.BooleanVar(value=False)

    def toggle_appearance():
        ctk.set_appearance_mode("dark" if dark_mode_var.get() else "light")

    ctk.CTkSwitch(
        section,
        text="Modo oscuro",
        variable=dark_mode_var,
        command=toggle_appearance,
    ).pack(anchor="w", padx=16, pady=(0, 16))



# Pestañas (contenedor)
def build_tabs():
    tabview = ctk.CTkTabview(
        app,
        fg_color=BG_COLOR,
        border_width=0,
        segmented_button_selected_color=("#D6D6D6", "#5C5C5C"),
        segmented_button_selected_hover_color=("#E6E6E6", "#4c4c4c"),
        segmented_button_unselected_color=("#E6E6E6", "#4c4c4c"),
        segmented_button_unselected_hover_color=("#D6D6D6", "#5C5C5C"),
        text_color=("#1B1F1B", "#EAF2EA"),
    )
    tabview._segmented_button.configure(border_width=0, corner_radius=0)
    tabview.pack(fill="both", expand=True, padx=24, pady=(0, 24))

    tab_datos = tabview.add("Datos de la planta")
    tab_cuenta = tabview.add("Cuenta")
    tab_opciones = tabview.add("Opciones")

    build_plant_data_tab(tab_datos)
    build_account_tab(tab_cuenta)
    build_settings_tab(tab_opciones)


#Arranque de la app
build_header()
build_tabs()

app.mainloop()