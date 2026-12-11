package com.example.vista;

import com.example.controlador.DepartamentoControlador;
import com.example.controlador.LocalizacionDptoControlador;
import com.example.dao.DepartamentoDAO;
import com.example.dao.EmpleadoDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class PanelDepartamentos extends JPanel {

    private static final String CONSULTA_DEPARTAMENTOS =
            "SELECT NumeroDpto, NombreDpto, DniDirector, "
            + "TO_CHAR(FechaIngresoDirector, 'YYYY-MM-DD') AS FechaIngreso "
            + "FROM DEPARTAMENTO ORDER BY NumeroDpto";

    private static final String CONSULTA_LOCALIZACIONES =
            "SELECT l.NumeroDpto AS NumeroDpto, d.NombreDpto AS NombreDepartamento, "
            + "l.UbicacionDpto AS Ubicacion "
            + "FROM LOCALIZACIONES_DPTO l "
            + "JOIN DEPARTAMENTO d ON l.NumeroDpto = d.NumeroDpto "
            + "ORDER BY l.NumeroDpto, l.UbicacionDpto";

    private final DepartamentoControlador departamentoControlador =
            new DepartamentoControlador();
    private final LocalizacionDptoControlador localizacionControlador =
            new LocalizacionDptoControlador();
    private final DepartamentoDAO departamentoDAO = new DepartamentoDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();

    private JTextField txtNumeroDpto;
    private JTextField txtNombreDpto;
    private JTextField txtFechaIngreso;
    private JTextField txtBuscar;
    private JComboBox<String> cmbDniDirector;
    private JTable tablaDepartamentos;
    private ResultSetTableModel modeloDepartamentos;
    private boolean editandoDepartamento;

    private JComboBox<String> cmbNumeroDpto;
    private JTextField txtUbicacion;
    private JTable tablaLocalizaciones;
    private ResultSetTableModel modeloLocalizaciones;
    private String ubicacionAnterior;

    public PanelDepartamentos() {
        setLayout(new BorderLayout(0, 12));
        setBackground(EstilosUI.FONDO_GENERAL);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(crearSeccionDepartamentos(), BorderLayout.NORTH);
        add(crearSeccionLocalizaciones(), BorderLayout.CENTER);

        cargarDniDirectores();
        cargarComboDepartamentos();
        refrescarTodo();
    }

    private JPanel crearSeccionDepartamentos() {
        JPanel seccion = crearSeccion("Departamentos");
        seccion.setLayout(new BorderLayout(8, 8));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        txtNumeroDpto = new JTextField(8);
        txtNombreDpto = new JTextField(18);
        txtFechaIngreso = new JTextField(10);
        cmbDniDirector = new JComboBox<String>();
        cmbDniDirector.addItem("Ninguno");
        EstilosUI.estilizarCampoTexto(
                txtNumeroDpto, "Número del departamento", false);
        EstilosUI.estilizarCampoTexto(
                txtNombreDpto, "Nombre del departamento", false);
        EstilosUI.estilizarCampoTexto(
                txtFechaIngreso, "AAAA-MM-DD", false);
        EstilosUI.estilizarCombo(cmbDniDirector);

        agregarCampo(formulario, c, 0, 0, "Número:", txtNumeroDpto);
        agregarCampo(formulario, c, 1, 0, "Nombre:", txtNombreDpto);
        agregarCampo(formulario, c, 2, 0, "Director:", cmbDniDirector);
        agregarCampo(formulario, c, 3, 0, "Fecha ingreso:", txtFechaIngreso);

        txtBuscar = new JTextField(16);
        EstilosUI.estilizarCampoTexto(
                txtBuscar, "Número o nombre", true);
        JButton btnBuscar = crearBoton("Buscar");
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                buscarDepartamentos();
            }
        });

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 1;
        formulario.add(new JLabel("Buscar por número o nombre:"), c);
        c.gridx = 1;
        c.gridwidth = 2;
        formulario.add(txtBuscar, c);
        c.gridx = 3;
        c.gridwidth = 1;
        formulario.add(btnBuscar, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setOpaque(false);
        JButton btnAgregar = crearBoton("Agregar");
        JButton btnActualizar = crearBoton("Actualizar");
        JButton btnEliminar = crearBoton("Eliminar");
        JButton btnLimpiar = crearBoton("Limpiar");

        agregarAccion(btnAgregar, new Runnable() {
            @Override
            public void run() {
                agregarDepartamento();
            }
        });
        agregarAccion(btnActualizar, new Runnable() {
            @Override
            public void run() {
                actualizarDepartamento();
            }
        });
        agregarAccion(btnEliminar, new Runnable() {
            @Override
            public void run() {
                eliminarDepartamento();
            }
        });
        agregarAccion(btnLimpiar, new Runnable() {
            @Override
            public void run() {
                limpiarDepartamento();
            }
        });

        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        JPanel parteSuperior = new JPanel(new BorderLayout());
        parteSuperior.setOpaque(false);
        parteSuperior.add(formulario, BorderLayout.CENTER);
        parteSuperior.add(botones, BorderLayout.SOUTH);
        seccion.add(parteSuperior, BorderLayout.NORTH);

        // ResultSetTableModel permite refrescar la consulta sin recrear la tabla.
        modeloDepartamentos = crearModelo(CONSULTA_DEPARTAMENTOS);
        tablaDepartamentos = crearTabla(modeloDepartamentos);
        tablaDepartamentos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                cargarFilaDepartamento();
            }
        });
        JScrollPane scrollDepartamentos =
                new JScrollPane(tablaDepartamentos);
        EstilosUI.estilizarScroll(scrollDepartamentos);
        seccion.add(scrollDepartamentos, BorderLayout.CENTER);
        return seccion;
    }

    private JPanel crearSeccionLocalizaciones() {
        JPanel seccion = crearSeccion("Localizaciones del Departamento");
        seccion.setLayout(new BorderLayout(8, 8));

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        formulario.setOpaque(false);
        cmbNumeroDpto = new JComboBox<String>();
        txtUbicacion = new JTextField(18);
        EstilosUI.estilizarCombo(cmbNumeroDpto);
        EstilosUI.estilizarCampoTexto(
                txtUbicacion, "Ubicación del departamento", false);

        formulario.add(new JLabel("Departamento:"));
        formulario.add(cmbNumeroDpto);
        formulario.add(new JLabel("Ubicación:"));
        formulario.add(txtUbicacion);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setOpaque(false);
        JButton btnAgregar = crearBoton("Agregar");
        JButton btnActualizar = crearBoton("Actualizar");
        JButton btnEliminar = crearBoton("Eliminar");
        JButton btnLimpiar = crearBoton("Limpiar");

        agregarAccion(btnAgregar, new Runnable() {
            @Override
            public void run() {
                agregarLocalizacion();
            }
        });
        agregarAccion(btnActualizar, new Runnable() {
            @Override
            public void run() {
                actualizarLocalizacion();
            }
        });
        agregarAccion(btnEliminar, new Runnable() {
            @Override
            public void run() {
                eliminarLocalizacion();
            }
        });
        agregarAccion(btnLimpiar, new Runnable() {
            @Override
            public void run() {
                limpiarLocalizacion();
            }
        });

        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        JPanel parteSuperior = new JPanel(new BorderLayout());
        parteSuperior.setOpaque(false);
        parteSuperior.add(formulario, BorderLayout.CENTER);
        parteSuperior.add(botones, BorderLayout.SOUTH);
        seccion.add(parteSuperior, BorderLayout.NORTH);

        modeloLocalizaciones = crearModelo(CONSULTA_LOCALIZACIONES);
        tablaLocalizaciones = crearTabla(modeloLocalizaciones);
        tablaLocalizaciones.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                cargarFilaLocalizacion();
            }
        });
        JScrollPane scrollLocalizaciones =
                new JScrollPane(tablaLocalizaciones);
        EstilosUI.estilizarScroll(scrollLocalizaciones);
        seccion.add(scrollLocalizaciones, BorderLayout.CENTER);
        return seccion;
    }

    private JPanel crearSeccion(String titulo) {
        JPanel seccion = new JPanel();
        EstilosUI.estilizarTarjeta(seccion, titulo);
        return seccion;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints c,
                              int columna, int fila, String etiqueta,
                              java.awt.Component campo) {
        c.gridx = columna;
        c.gridy = fila;
        c.gridwidth = 1;
        panel.add(new JLabel(etiqueta), c);
        c.gridy = fila + 1;
        panel.add(campo, c);
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        if ("Agregar".equals(texto)) {
            EstilosUI.estilizarBoton(
                    boton, EstilosUI.PRIMARIO, Color.WHITE);
        } else if ("Actualizar".equals(texto)
                || "Buscar".equals(texto)) {
            EstilosUI.estilizarBoton(
                    boton, EstilosUI.SECUNDARIO, Color.WHITE);
        } else if ("Eliminar".equals(texto)) {
            EstilosUI.estilizarBoton(
                    boton, EstilosUI.PELIGRO, Color.WHITE);
        } else {
            EstilosUI.estilizarBoton(
                    boton, EstilosUI.NEUTRO, EstilosUI.TEXTO_PRINCIPAL);
        }
        return boton;
    }

    private void agregarAccion(JButton boton, final Runnable accion) {
        boton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                accion.run();
            }
        });
    }

    private JTable crearTabla(ResultSetTableModel modelo) {
        JTable tabla = modelo == null ? new JTable() : new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultEditor(Object.class, null);
        EstilosUI.estilizarTabla(tabla);
        return tabla;
    }

    private ResultSetTableModel crearModelo(String consulta) {
        try {
            return new ResultSetTableModel(consulta);
        } catch (SQLException e) {
            mostrarError("No se pudo cargar la tabla: " + e.getMessage());
            return null;
        }
    }

    public void cargarDniDirectores() {
        String seleccionado = (String) cmbDniDirector.getSelectedItem();
        cmbDniDirector.removeAllItems();
        cmbDniDirector.addItem("Ninguno");

        try {
            List<String> dniEmpleados = empleadoDAO.listarDniEmpleados();
            for (String dni : dniEmpleados) {
                cmbDniDirector.addItem(dni);
            }
            if (seleccionado != null && contieneItem(cmbDniDirector, seleccionado)) {
                cmbDniDirector.setSelectedItem(seleccionado);
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los DNI de empleados: "
                    + e.getMessage());
        }
    }

    private void cargarComboDepartamentos() {
        String seleccionado = (String) cmbNumeroDpto.getSelectedItem();
        cmbNumeroDpto.removeAllItems();

        try {
            List<String> departamentos = departamentoDAO.listarDepartamentosCombo();
            for (String departamento : departamentos) {
                cmbNumeroDpto.addItem(departamento);
            }
            if (seleccionado != null && contieneItem(cmbNumeroDpto, seleccionado)) {
                cmbNumeroDpto.setSelectedItem(seleccionado);
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los departamentos: "
                    + e.getMessage());
        }
    }

    private boolean contieneItem(JComboBox<String> combo, String item) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (item.equals(combo.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void agregarDepartamento() {
        String resultado = departamentoControlador.agregar(
                txtNumeroDpto.getText(),
                txtNombreDpto.getText(),
                (String) cmbDniDirector.getSelectedItem(),
                txtFechaIngreso.getText());
        mostrarResultado(resultado, "Departamento agregado.");
        if ("OK".equals(resultado)) {
            refrescarTodo();
            cargarComboDepartamentos();
            limpiarDepartamento();
        }
    }

    private void actualizarDepartamento() {
        if (!editandoDepartamento) {
            mostrarError("Seleccione un departamento de la tabla.");
            return;
        }
        String resultado = departamentoControlador.actualizar(
                txtNumeroDpto.getText(),
                txtNombreDpto.getText(),
                (String) cmbDniDirector.getSelectedItem(),
                txtFechaIngreso.getText());
        mostrarResultado(resultado, "Departamento actualizado.");
        if ("OK".equals(resultado)) {
            refrescarTablaDepartamentos();
            limpiarDepartamento();
        }
    }

    private void eliminarDepartamento() {
        if (!editandoDepartamento) {
            mostrarError("Seleccione un departamento de la tabla.");
            return;
        }
        String resultado = departamentoControlador.eliminar(txtNumeroDpto.getText());
        mostrarResultado(resultado, "Departamento eliminado.");
        if ("OK".equals(resultado)) {
            refrescarTodo();
            cargarComboDepartamentos();
            limpiarDepartamento();
        }
    }

    private void limpiarDepartamento() {
        txtNumeroDpto.setText("");
        txtNombreDpto.setText("");
        txtFechaIngreso.setText("");
        cmbDniDirector.setSelectedItem("Ninguno");
        txtNumeroDpto.setEnabled(true);
        editandoDepartamento = false;
        tablaDepartamentos.clearSelection();
    }

    private void buscarDepartamentos() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            refrescarTablaDepartamentos();
            return;
        }

        try {
            int numero = Integer.parseInt(texto);
            establecerConsultaDepartamentos(
                    "SELECT NumeroDpto, NombreDpto, DniDirector, "
                    + "TO_CHAR(FechaIngresoDirector, 'YYYY-MM-DD') AS FechaIngreso "
                    + "FROM DEPARTAMENTO WHERE NumeroDpto=" + numero
                    + " ORDER BY NumeroDpto");
        } catch (NumberFormatException e) {
            String nombre = texto.replace("'", "''");
            establecerConsultaDepartamentos(
                    "SELECT NumeroDpto, NombreDpto, DniDirector, "
                    + "TO_CHAR(FechaIngresoDirector, 'YYYY-MM-DD') AS FechaIngreso "
                    + "FROM DEPARTAMENTO WHERE UPPER(NombreDpto) LIKE "
                    + "UPPER('%" + nombre + "%') ORDER BY NumeroDpto");
        }
    }

    private void cargarFilaDepartamento() {
        int fila = tablaDepartamentos.getSelectedRow();
        if (fila < 0) {
            return;
        }

        txtNumeroDpto.setText(valorComoTexto(
                tablaDepartamentos.getValueAt(fila, 0)));
        txtNombreDpto.setText(valorComoTexto(
                tablaDepartamentos.getValueAt(fila, 1)));

        String dni = valorComoTexto(tablaDepartamentos.getValueAt(fila, 2));
        if (dni.isEmpty()) {
            dni = "Ninguno";
        }
        cmbDniDirector.setSelectedItem(dni);
        txtFechaIngreso.setText(valorComoTexto(
                tablaDepartamentos.getValueAt(fila, 3)));

        txtNumeroDpto.setEnabled(false);
        editandoDepartamento = true;
    }

    private void agregarLocalizacion() {
        String resultado = localizacionControlador.agregar(
                obtenerNumeroDptoCombo(), txtUbicacion.getText());
        mostrarResultado(resultado, "Ubicación agregada.");
        if ("OK".equals(resultado)) {
            refrescarTablaLocalizaciones();
            limpiarLocalizacion();
        }
    }

    private void actualizarLocalizacion() {
        if (ubicacionAnterior == null) {
            mostrarError("Seleccione una ubicación de la tabla.");
            return;
        }
        String resultado = localizacionControlador.actualizar(
                obtenerNumeroDptoCombo(), ubicacionAnterior, txtUbicacion.getText());
        mostrarResultado(resultado, "Ubicación actualizada.");
        if ("OK".equals(resultado)) {
            refrescarTablaLocalizaciones();
            limpiarLocalizacion();
        }
    }

    private void eliminarLocalizacion() {
        if (ubicacionAnterior == null) {
            mostrarError("Seleccione una ubicación de la tabla.");
            return;
        }
        String resultado = localizacionControlador.eliminar(
                obtenerNumeroDptoCombo(), ubicacionAnterior);
        mostrarResultado(resultado, "Ubicación eliminada.");
        if ("OK".equals(resultado)) {
            refrescarTablaLocalizaciones();
            limpiarLocalizacion();
        }
    }

    private void limpiarLocalizacion() {
        txtUbicacion.setText("");
        ubicacionAnterior = null;
        cmbNumeroDpto.setEnabled(true);
        tablaLocalizaciones.clearSelection();
    }

    private void cargarFilaLocalizacion() {
        int fila = tablaLocalizaciones.getSelectedRow();
        if (fila < 0) {
            return;
        }

        String numero = valorComoTexto(tablaLocalizaciones.getValueAt(fila, 0));
        seleccionarNumeroDpto(numero);
        ubicacionAnterior = valorComoTexto(tablaLocalizaciones.getValueAt(fila, 2));
        txtUbicacion.setText(ubicacionAnterior);
        cmbNumeroDpto.setEnabled(false);
    }

    private void seleccionarNumeroDpto(String numero) {
        for (int i = 0; i < cmbNumeroDpto.getItemCount(); i++) {
            String item = cmbNumeroDpto.getItemAt(i);
            if (item.startsWith(numero + " - ")) {
                cmbNumeroDpto.setSelectedIndex(i);
                return;
            }
        }
    }

    private String obtenerNumeroDptoCombo() {
        String item = (String) cmbNumeroDpto.getSelectedItem();
        if (item == null) {
            return "";
        }
        return item.split(" - ", 2)[0];
    }

    private void refrescarTodo() {
        refrescarTablaDepartamentos();
        refrescarTablaLocalizaciones();
    }

    private void refrescarTablaDepartamentos() {
        establecerConsultaDepartamentos(CONSULTA_DEPARTAMENTOS);
    }

    private void establecerConsultaDepartamentos(String consulta) {
        if (modeloDepartamentos == null) {
            return;
        }
        try {
            modeloDepartamentos.establecerConsulta(consulta);
        } catch (SQLException e) {
            mostrarError("No se pudo refrescar departamentos: " + e.getMessage());
        }
    }

    private void refrescarTablaLocalizaciones() {
        if (modeloLocalizaciones == null) {
            return;
        }
        try {
            modeloLocalizaciones.establecerConsulta(CONSULTA_LOCALIZACIONES);
        } catch (SQLException e) {
            mostrarError("No se pudo refrescar ubicaciones: " + e.getMessage());
        }
    }

    private void mostrarResultado(String resultado, String mensajeExito) {
        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this, mensajeExito,
                    "Operación correcta", JOptionPane.INFORMATION_MESSAGE);
        } else {
            mostrarError(resultado);
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String valorComoTexto(Object valor) {
        return valor == null ? "" : String.valueOf(valor);
    }
}
