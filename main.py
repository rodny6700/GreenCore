import customtkinter as ctk

DEVICE_NAME = "SIU"
BG_COLOR = ("#EBEBEB", "#242424")

app = ctk.CTk()
ctk.set_appearance_mode("light")
app.title("GreenCore")
app.geometry("960x640")
app.configure(fg_color=BG_COLOR)

# --- Encabezado ---
header = ctk.CTkFrame(app, fg_color="transparent")
header.pack(fill="x", padx=24, pady=(20, 10))

title_label = ctk.CTkLabel(
    header,
    text="GreenCore",
    font=("Segoe UI", 22, "bold"),
)
title_label.pack(side="left")

subtitle_label = ctk.CTkLabel(
    header,
    text="Monitor de tu planta",
    font=("Segoe UI", 15),
    text_color="gray",
)
subtitle_label.pack(side="left", padx=(12, 0))

# --- Pestañas ---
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
tabview._segmented_button.configure(border_width=0)
tabview._segmented_button.configure(corner_radius=0)
tabview.pack(fill="both", expand=True, padx=24, pady=(0, 24))

tab_datos = tabview.add("Datos de la planta")
tab_cuenta = tabview.add("Cuenta")
tab_opciones = tabview.add("Opciones")

# --- Contenido de "Datos de la planta" ---
banner = ctk.CTkFrame(tab_datos, corner_radius=12)
banner.pack(fill="x", padx=8, pady=8)

banner_title = ctk.CTkLabel(
    banner,
    text="Dispositivo no conectado",
    font=("Segoe UI", 14, "bold"),
)
banner_title.pack(side="left", padx=16, pady=12)

banner_subtitle = ctk.CTkLabel(
    banner,
    text=f"Conecta tu {DEVICE_NAME} para empezar a ver los datos en tiempo real.",
    font=("Segoe UI", 13),
    text_color="gray",
)
banner_subtitle.pack(side="left", padx=(0, 16), pady=12)

# --- Tarjetas de sensores ---
SENSORS = [
    ("Temperatura", "°C"),
    ("Humedad de la tierra", "%"),
    ("Calidad del aire", "ppm"),
    ("Nivel de líquido", "%"),
    ("Luz", "lux"),
]

grid_frame = ctk.CTkFrame(tab_datos, fg_color="transparent")
grid_frame.pack(fill="both", expand=True, padx=8, pady=(0, 8))

columns = 3
for index, (name, unit) in enumerate(SENSORS):
    row = index // columns
    col = index % columns
    grid_frame.grid_columnconfigure(col, weight=1)
    grid_frame.grid_rowconfigure(row, weight=1)

    card = ctk.CTkFrame(grid_frame, corner_radius=12)
    card.grid(row=row, column=col, padx=8, pady=8, sticky="nsew")

    name_label = ctk.CTkLabel(
        card,
        text=name,
        font=("Segoe UI", 14, "bold"),
    )
    name_label.pack(anchor="w", padx=16, pady=(14, 4))

    value_label = ctk.CTkLabel(
        card,
        text=f"-- {unit}",
        font=("Segoe UI", 22),
        text_color="gray",
    )
    value_label.pack(anchor="w", padx=16, pady=(0, 14))

# --- Contenido de "Cuenta" ---
account_card = ctk.CTkFrame(tab_cuenta, corner_radius=12)
account_card.place(relx=0.5, rely=0.5, anchor="center")

login_frame = ctk.CTkFrame(account_card, fg_color="transparent")
register_frame = ctk.CTkFrame(account_card, fg_color="transparent")


def show_register():
    login_frame.pack_forget()
    register_frame.pack(padx=40, pady=28)


def show_login():
    register_frame.pack_forget()
    login_frame.pack(padx=40, pady=28)


# --- Formulario de inicio de sesión ---
ctk.CTkLabel(
    login_frame,
    text="Inicia sesión",
    font=("Segoe UI", 20, "bold"),
).pack(pady=(0, 18))

email_entry = ctk.CTkEntry(
    login_frame, placeholder_text="Correo electrónico", width=260, height=45
)
email_entry.pack(pady=8)

password_entry = ctk.CTkEntry(
    login_frame, placeholder_text="Contraseña", show="•", width=260, height=45
)
password_entry.pack(pady=8)


def toggle_password():
    if show_password_var.get():
        password_entry.configure(show="")
    else:
        password_entry.configure(show="•")


show_password_var = ctk.BooleanVar(value=False)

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
    fg_color=("#3E8E5A", "#4CAF6E"),
    hover_color=("#347A4C", "#3F9860"),
).pack(pady=(16, 12))

ctk.CTkButton(
    login_frame,
    text="¿No tienes cuenta? Regístrate",
    fg_color="transparent",
    hover=False,
    text_color=("#3E8E5A", "#4CAF6E"),
    font=("Segoe UI", 12),
    command=show_register,
).pack(pady=(0, 20))


# --- Formulario de registro ---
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
    register_frame, placeholder_text="Confirmar contraseña", show="•", width=260, height=45
)
confirm_password_entry.pack(pady=(8, 16))

ctk.CTkButton(
    register_frame,
    text="Registrarme",
    height=45,
    font=("Segoe UI", 15, "bold"),
    fg_color=("#3E8E5A", "#4CAF6E"),
    hover_color=("#347A4C", "#3F9860"),
).pack(pady=(0, 12))

ctk.CTkButton(
    register_frame,
    text="¿Ya tienes cuenta? Inicia sesión",
    fg_color="transparent",
    hover=False,
    text_color=("#3E8E5A", "#4CAF6E"),
    font=("Segoe UI", 12),
    command=show_login,
).pack(pady=(0, 20))

# Al abrir la app, se muestra el login primero
show_login()

# --- Contenido de "Opciones" ---
def toggle_appearance():
    if dark_mode_var.get():
        ctk.set_appearance_mode("dark")
    else:
        ctk.set_appearance_mode("light")

appearance_section = ctk.CTkFrame(tab_opciones, corner_radius=12)
appearance_section.pack(fill="x", padx=8, pady=8)

appearance_title = ctk.CTkLabel(
    appearance_section,
    text="Apariencia",
    font=("Segoe UI", 14, "bold"),
)
appearance_title.pack(anchor="w", padx=16, pady=(16, 4))

dark_mode_var = ctk.BooleanVar(value=False)

dark_mode_switch = ctk.CTkSwitch(
    appearance_section,
    text="Modo oscuro",
    variable=dark_mode_var,
    command=toggle_appearance,
)
dark_mode_switch.pack(anchor="w", padx=16, pady=(0, 16))

app.mainloop()