from PySide6.QtWidgets import (
    QApplication, QWidget, QLabel, QVBoxLayout, QFrame, QTabWidget
)

app = QApplication([])

window = QWidget()
window.setWindowTitle("Monitor Ambiental")
window.resize(500, 400)

# --- Pestaña 1: Datos de la planta ---
tarjeta = QFrame()
tarjeta.setStyleSheet("background-color: white; border: 1px solid gray; border-radius: 8px;")

texto = QLabel("Humedad de la tierra: Sin datos")
texto.setStyleSheet("color: black;")

tarjeta_layout = QVBoxLayout()
tarjeta_layout.addWidget(texto)
tarjeta.setLayout(tarjeta_layout)

pestana_datos = QWidget()
layout_datos = QVBoxLayout()
layout_datos.addWidget(tarjeta)
pestana_datos.setLayout(layout_datos)

pestana_cuenta = QWidget()
layout_cuenta = QVBoxLayout()
layout_cuenta.addWidget(QLabel("Acá va a ir la info de la cuenta"))
pestana_cuenta.setLayout(layout_cuenta)

pestana_opciones = QWidget()
layout_opciones = QVBoxLayout()
layout_opciones.addWidget(QLabel("Acá van a ir las opciones (modo noche, etc.)"))
pestana_opciones.setLayout(layout_opciones)

pestanas = QTabWidget()
pestanas.addTab(pestana_datos, "Datos de la planta")
pestanas.addTab(pestana_cuenta, "Cuenta")
pestanas.addTab(pestana_opciones, "Opciones")

layout_principal = QVBoxLayout()
layout_principal.addWidget(pestanas)
window.setLayout(layout_principal)

window.show()

app.exec()