package com.example.vista;

import com.example.controlador.ProyectoControlador;
import com.example.dao.DepartamentoDAO;
import com.example.dao.ProyectoDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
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

public class PanelProyectos extends JPanel {

    private final ProyectoControlador proyectoControlador =
            new ProyectoControlador();
    private final ProyectoDAO proyectoDAO = new ProyectoDAO();
    private final DepartamentoDAO departamentoDAO = new DepartamentoDAO();

    private JTextField txtNumProyecto;
    private JTextField txtNombreProyecto;
    private JTextField txtUbicacionProyecto;
    private JTextField txtBuscar;
    private JComboBox<String> cmbDepartamento;
    private JTable tablaProyectos;
    private ResultSetTableModel modeloProyectos;
    private boolean editando;

    public PanelProyectos() {
        setLayout(new BorderLayout(10, 10));
        setBackground(EstilosUI.FONDO_GENERAL);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(crearFormulario(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);

        recargarCombos();
        refrescarTabla();
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        EstilosUI.estilizarTarjeta(panel, "Datos del proyecto");

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        txtNumProyecto = new JTextField(8);
        txtNombreProyecto = new JTextField(18);
        txtUbicacionProyecto = new JTextField(18);
        cmbDepartamento = new JComboBox<String>();
        EstilosUI.estilizarCampoTexto(
                txtNumProyecto, "Número del proyecto", false);
        EstilosUI.estilizarCampoTexto(
                txtNombreProyecto, "Nombre del proyecto", false);
        EstilosUI.estilizarCampoTexto(
                txtUbicacionProyecto, "Ubicación del proyecto", false);
        EstilosUI.estilizarCombo(cmbDepartamento);

        agregarCampo(campos, c, 0, "Número:", txtNumProyecto);
        agregarCampo(campos, c, 1, "Nombre:", txtNombreProyecto);
        agregarCampo(campos, c, 2, "Ubicación:", txtUbicacionProyecto);
        agregarCampo(campos, c, 3, "Departamento:", cmbDepartamento);

        txtBuscar = new JTextField(18);
        EstilosUI.estilizarCampoTexto(
                txtBuscar, "Número, nombre o ubicación", true);
        JButton btnBuscar = crearBoton("Buscar");
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                buscarProyectos();
            }
        });

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 1;
        campos.add(new JLabel("Buscar por número, nombre o ubicación:"), c);
        c.gridx = 1;
        c.gridwidth = 2;
        campos.add(txtBuscar, c);
        c.gridx = 3;
        c.gridwidth = 1;
        campos.add(btnBuscar, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setOpaque(false);
        JButton btnAgregar = crearBoton("Agregar");
        JButton btnActualizar = crearBoton("Actualizar");
        JButton btnEliminar = crearBoton("Eliminar");
        JButton btnLimpiar = crearBoton("Limpiar");

        agregarAccion(btnAgregar, new Runnable() {
            @Override
            public void run() {
                agregarProyecto();
            }
        });
        agregarAccion(btnActualizar, new Runnable() {
            @Override
            public void run() {
                actualizarProyecto();
            }
        });
        agregarAccion(btnEliminar, new Runnable() {
            @Override
            public void run() {
                eliminarProyecto();
            }
        });
        agregarAccion(btnLimpiar, new Runnable() {
            @Override
            public void run() {
                limpiarFormulario();
            }
        });

        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        panel.add(campos, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        EstilosUI.estilizarTarjeta(panel, "Proyectos");

        modeloProyectos = crearModelo(proyectoDAO.obtenerConsultaTodos());
        tablaProyectos = modeloProyectos == null
                ? new JTable() : new JTable(modeloProyectos);
        tablaProyectos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProyectos.getTableHeader().setReorderingAllowed(false);
        tablaProyectos.setDefaultEditor(Object.class, null);
        EstilosUI.estilizarTabla(tablaProyectos);
        tablaProyectos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                cargarFilaSeleccionada();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaProyectos);
        EstilosUI.estilizarScroll(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints c,
                              int columna, String etiqueta,
                              java.awt.Component campo) {
        c.gridx = columna;
        c.gridy = 0;
        c.gridwidth = 1;
        panel.add(new JLabel(etiqueta), c);
        c.gridy = 1;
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

    public void recargarCombos() {
        String seleccionado = (String) cmbDepartamento.getSelectedItem();
        cmbDepartamento.removeAllItems();

        try {
            List<String> departamentos =
                    departamentoDAO.listarDepartamentosCombo();
            for (String departamento : departamentos) {
                cmbDepartamento.addItem(departamento);
            }
            if (seleccionado != null
                    && contieneItem(cmbDepartamento, seleccionado)) {
                cmbDepartamento.setSelectedItem(seleccionado);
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

    private void agregarProyecto() {
        String resultado = proyectoControlador.agregar(
                txtNumProyecto.getText(),
                txtNombreProyecto.getText(),
                txtUbicacionProyecto.getText(),
                (String) cmbDepartamento.getSelectedItem());
        mostrarResultado(resultado, "Proyecto agregado.");
        if ("OK".equals(resultado)) {
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void actualizarProyecto() {
        if (!editando) {
            mostrarError("Seleccione un proyecto de la tabla.");
            return;
        }

        String resultado = proyectoControlador.actualizar(
                txtNumProyecto.getText(),
                txtNombreProyecto.getText(),
                txtUbicacionProyecto.getText(),
                (String) cmbDepartamento.getSelectedItem());
        mostrarResultado(resultado, "Proyecto actualizado.");
        if ("OK".equals(resultado)) {
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void eliminarProyecto() {
        if (!editando) {
            mostrarError("Seleccione un proyecto de la tabla.");
            return;
        }

        String resultado = proyectoControlador.eliminar(
                txtNumProyecto.getText());
        mostrarResultado(resultado, "Proyecto eliminado.");
        if ("OK".equals(resultado)) {
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void buscarProyectos() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            refrescarTabla();
            return;
        }

        establecerConsulta(proyectoDAO.obtenerConsultaBusqueda(texto));
    }

    private void cargarFilaSeleccionada() {
        int fila = tablaProyectos.getSelectedRow();
        if (fila < 0) {
            return;
        }

        txtNumProyecto.setText(valorComoTexto(
                tablaProyectos.getValueAt(fila, 0)));
        txtNombreProyecto.setText(valorComoTexto(
                tablaProyectos.getValueAt(fila, 1)));
        txtUbicacionProyecto.setText(valorComoTexto(
                tablaProyectos.getValueAt(fila, 2)));

        String numeroDepartamento = valorComoTexto(
                tablaProyectos.getValueAt(fila, 3));
        seleccionarDepartamento(numeroDepartamento);

        txtNumProyecto.setEnabled(false);
        editando = true;
    }

    private void seleccionarDepartamento(String numeroDepartamento) {
        for (int i = 0; i < cmbDepartamento.getItemCount(); i++) {
            String item = cmbDepartamento.getItemAt(i);
            if (item.startsWith(numeroDepartamento + " - ")) {
                cmbDepartamento.setSelectedIndex(i);
                return;
            }
        }
    }

    private void limpiarFormulario() {
        txtNumProyecto.setText("");
        txtNombreProyecto.setText("");
        txtUbicacionProyecto.setText("");
        txtBuscar.setText("");
        txtNumProyecto.setEnabled(true);
        editando = false;
        tablaProyectos.clearSelection();
        if (cmbDepartamento.getItemCount() > 0) {
            cmbDepartamento.setSelectedIndex(0);
        }
    }

    private void refrescarTabla() {
        establecerConsulta(proyectoDAO.obtenerConsultaTodos());
    }

    private void establecerConsulta(String consulta) {
        if (modeloProyectos == null) {
            return;
        }
        try {
            modeloProyectos.establecerConsulta(consulta);
        } catch (SQLException e) {
            mostrarError("No se pudo cargar la tabla: " + e.getMessage());
        }
    }

    private ResultSetTableModel crearModelo(String consulta) {
        try {
            return new ResultSetTableModel(consulta);
        } catch (SQLException e) {
            mostrarError("No se pudo cargar la tabla: " + e.getMessage());
            return null;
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
