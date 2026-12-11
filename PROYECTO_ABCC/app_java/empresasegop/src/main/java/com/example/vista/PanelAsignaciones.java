package com.example.vista;

import com.example.controlador.SubordinadoControlador;
import com.example.controlador.TrabajaEnControlador;
import com.example.dao.EmpleadoDAO;
import com.example.dao.ProyectoDAO;
import com.example.dao.SubordinadoDAO;
import com.example.dao.TrabajaEnDAO;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class PanelAsignaciones extends JPanel {

    private final TrabajaEnControlador trabajaEnControlador =
            new TrabajaEnControlador();
    private final SubordinadoControlador subordinadoControlador =
            new SubordinadoControlador();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final ProyectoDAO proyectoDAO = new ProyectoDAO();
    private final TrabajaEnDAO trabajaEnDAO = new TrabajaEnDAO();
    private final SubordinadoDAO subordinadoDAO = new SubordinadoDAO();

    private JComboBox<String> cmbEmpleadoTrabaja;
    private JComboBox<String> cmbProyectoTrabaja;
    private JTextField txtHoras;
    private JLabel lblTotalHoras;
    private JTable tablaTrabaja;
    private ResultSetTableModel modeloTrabaja;
    private boolean editandoTrabaja;

    private JComboBox<String> cmbEmpleadoSubordinado;
    private JTextField txtNombreSubordinado;
    private JComboBox<String> cmbSexo;
    private JTextField txtFechaNac;
    private JTextField txtRelacion;
    private JTable tablaSubordinados;
    private ResultSetTableModel modeloSubordinados;
    private boolean editandoSubordinado;

    private JTextField txtBuscarVista;
    private JTable tablaVista;
    private ResultSetTableModel modeloVista;

    public PanelAsignaciones() {
        setLayout(new BorderLayout());
        setBackground(EstilosUI.FONDO_GENERAL);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JTabbedPane pestañasInternas = new JTabbedPane();
        pestañasInternas.addTab("TRABAJA_EN", crearPanelTrabajaEn());
        pestañasInternas.addTab("SUBORDINADO", crearPanelSubordinados());
        pestañasInternas.addTab("Vista Multitabla", crearPanelVista());
        add(pestañasInternas, BorderLayout.CENTER);

        recargarTodo();
    }

    private JPanel crearPanelTrabajaEn() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(EstilosUI.FONDO_GENERAL);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formulario = crearBordeFormulario("Asignación de proyecto");
        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        cmbEmpleadoTrabaja = new JComboBox<String>();
        cmbProyectoTrabaja = new JComboBox<String>();
        txtHoras = new JTextField(10);
        lblTotalHoras = new JLabel("Total horas del empleado: 0");
        EstilosUI.estilizarCombo(cmbEmpleadoTrabaja);
        EstilosUI.estilizarCombo(cmbProyectoTrabaja);
        EstilosUI.estilizarCampoTexto(
                txtHoras, "Horas asignadas", false);

        agregarCampo(campos, c, 0, "Empleado:", cmbEmpleadoTrabaja);
        agregarCampo(campos, c, 1, "Proyecto:", cmbProyectoTrabaja);
        agregarCampo(campos, c, 2, "Horas:", txtHoras);

        c.gridx = 3;
        c.gridy = 0;
        campos.add(new JLabel("Función Oracle:"), c);
        c.gridy = 1;
        campos.add(lblTotalHoras, c);

        cmbEmpleadoTrabaja.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                actualizarTotalHoras();
            }
        });

        JPanel botones = crearBotones(
                new Runnable() {
                    @Override
                    public void run() {
                        agregarTrabajaEn();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        actualizarTrabajaEn();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        eliminarTrabajaEn();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        limpiarTrabajaEn();
                    }
                });

        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(botones, BorderLayout.SOUTH);
        panel.add(formulario, BorderLayout.NORTH);

        modeloTrabaja = crearModelo(trabajaEnDAO.obtenerConsultaTodos());
        tablaTrabaja = crearTabla(modeloTrabaja);
        tablaTrabaja.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                cargarFilaTrabajaEn();
            }
        });
        JScrollPane scroll = new JScrollPane(tablaTrabaja);
        EstilosUI.estilizarScroll(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelSubordinados() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(EstilosUI.FONDO_GENERAL);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formulario = crearBordeFormulario("Datos del subordinado");
        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        cmbEmpleadoSubordinado = new JComboBox<String>();
        txtNombreSubordinado = new JTextField(16);
        cmbSexo = new JComboBox<String>();
        cmbSexo.addItem("M");
        cmbSexo.addItem("F");
        txtFechaNac = new JTextField(10);
        txtRelacion = new JTextField(16);
        EstilosUI.estilizarCombo(cmbEmpleadoSubordinado);
        EstilosUI.estilizarCampoTexto(
                txtNombreSubordinado, "Nombre del subordinado", false);
        EstilosUI.estilizarCombo(cmbSexo);
        EstilosUI.estilizarCampoTexto(
                txtFechaNac, "AAAA-MM-DD", false);
        EstilosUI.estilizarCampoTexto(
                txtRelacion, "Relación familiar", false);

        agregarCampo(campos, c, 0, "Empleado:", cmbEmpleadoSubordinado);
        agregarCampo(campos, c, 1, "Nombre:", txtNombreSubordinado);
        agregarCampo(campos, c, 2, "Sexo:", cmbSexo);
        agregarCampo(campos, c, 3, "Fecha nac. (AAAA-MM-DD):", txtFechaNac);
        agregarCampo(campos, c, 4, "Relación:", txtRelacion);

        JPanel botones = crearBotones(
                new Runnable() {
                    @Override
                    public void run() {
                        agregarSubordinado();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        actualizarSubordinado();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        eliminarSubordinado();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        limpiarSubordinado();
                    }
                });

        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(botones, BorderLayout.SOUTH);
        panel.add(formulario, BorderLayout.NORTH);

        modeloSubordinados = crearModelo(subordinadoDAO.obtenerConsultaTodos());
        tablaSubordinados = crearTabla(modeloSubordinados);
        tablaSubordinados.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                cargarFilaSubordinado();
            }
        });
        JScrollPane scroll = new JScrollPane(tablaSubordinados);
        EstilosUI.estilizarScroll(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelVista() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(EstilosUI.FONDO_GENERAL);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.setOpaque(false);
        txtBuscarVista = new JTextField(24);
        EstilosUI.estilizarCampoTexto(
                txtBuscarVista, "Empleado, proyecto o departamento", true);
        JButton btnBuscar = crearBoton("Buscar");
        JButton btnRefrescar = crearBoton("Refrescar");

        barra.add(new JLabel("Empleado, proyecto o departamento:"));
        barra.add(txtBuscarVista);
        barra.add(btnBuscar);
        barra.add(btnRefrescar);

        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                buscarVista();
            }
        });
        btnRefrescar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                txtBuscarVista.setText("");
                refrescarVista();
            }
        });

        panel.add(barra, BorderLayout.NORTH);
        modeloVista = crearModelo(trabajaEnDAO.obtenerConsultaVista());
        tablaVista = crearTabla(modeloVista);
        JScrollPane scroll = new JScrollPane(tablaVista);
        EstilosUI.estilizarScroll(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearBordeFormulario(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        EstilosUI.estilizarTarjeta(panel, titulo);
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

    private JPanel crearBotones(Runnable agregar, Runnable actualizar,
                                Runnable eliminar, Runnable limpiar) {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setOpaque(false);
        JButton btnAgregar = crearBoton("Agregar");
        JButton btnActualizar = crearBoton("Actualizar");
        JButton btnEliminar = crearBoton("Eliminar");
        JButton btnLimpiar = crearBoton("Limpiar");

        agregarAccion(btnAgregar, agregar);
        agregarAccion(btnActualizar, actualizar);
        agregarAccion(btnEliminar, eliminar);
        agregarAccion(btnLimpiar, limpiar);

        botones.add(btnAgregar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        return botones;
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        if ("Agregar".equals(texto)) {
            EstilosUI.estilizarBoton(
                    boton, EstilosUI.PRIMARIO, Color.WHITE);
        } else if ("Actualizar".equals(texto)
                || "Buscar".equals(texto)
                || "Refrescar".equals(texto)) {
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

    public void recargarTodo() {
        recargarComboEmpleadosTrabaja();
        recargarComboProyectos();
        recargarComboEmpleadosSubordinado();
        refrescarTrabajaEn();
        refrescarSubordinados();
        refrescarVista();
    }

    private void recargarComboEmpleadosTrabaja() {
        String seleccionado = (String) cmbEmpleadoTrabaja.getSelectedItem();
        cmbEmpleadoTrabaja.removeAllItems();
        cargarEmpleados(cmbEmpleadoTrabaja);
        restaurarSeleccion(cmbEmpleadoTrabaja, seleccionado);
        actualizarTotalHoras();
    }

    private void recargarComboProyectos() {
        String seleccionado = (String) cmbProyectoTrabaja.getSelectedItem();
        cmbProyectoTrabaja.removeAllItems();
        try {
            List<String> proyectos = proyectoDAO.listarProyectosCombo();
            for (String proyecto : proyectos) {
                cmbProyectoTrabaja.addItem(proyecto);
            }
            restaurarSeleccion(cmbProyectoTrabaja, seleccionado);
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los proyectos: "
                    + e.getMessage());
        }
    }

    private void recargarComboEmpleadosSubordinado() {
        String seleccionado =
                (String) cmbEmpleadoSubordinado.getSelectedItem();
        cmbEmpleadoSubordinado.removeAllItems();
        cargarEmpleados(cmbEmpleadoSubordinado);
        restaurarSeleccion(cmbEmpleadoSubordinado, seleccionado);
    }

    private void cargarEmpleados(JComboBox<String> combo) {
        try {
            List<String> empleados = empleadoDAO.listarDniEmpleados();
            for (String empleado : empleados) {
                combo.addItem(empleado);
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los empleados: "
                    + e.getMessage());
        }
    }

    private void restaurarSeleccion(JComboBox<String> combo, String seleccionado) {
        if (seleccionado != null && contieneItem(combo, seleccionado)) {
            combo.setSelectedItem(seleccionado);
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

    private void agregarTrabajaEn() {
        String resultado = trabajaEnControlador.agregar(
                (String) cmbEmpleadoTrabaja.getSelectedItem(),
                (String) cmbProyectoTrabaja.getSelectedItem(),
                txtHoras.getText());
        mostrarResultado(resultado, "Asignación agregada.");
        if ("OK".equals(resultado)) {
            refrescarTrabajaEn();
            limpiarTrabajaEn();
        }
    }

    private void actualizarTrabajaEn() {
        if (!editandoTrabaja) {
            mostrarError("Seleccione una asignación de la tabla.");
            return;
        }
        String resultado = trabajaEnControlador.actualizar(
                (String) cmbEmpleadoTrabaja.getSelectedItem(),
                (String) cmbProyectoTrabaja.getSelectedItem(),
                txtHoras.getText());
        mostrarResultado(resultado, "Asignación actualizada.");
        if ("OK".equals(resultado)) {
            refrescarTrabajaEn();
            limpiarTrabajaEn();
        }
    }

    private void eliminarTrabajaEn() {
        if (!editandoTrabaja) {
            mostrarError("Seleccione una asignación de la tabla.");
            return;
        }
        String resultado = trabajaEnControlador.eliminar(
                (String) cmbEmpleadoTrabaja.getSelectedItem(),
                (String) cmbProyectoTrabaja.getSelectedItem());
        mostrarResultado(resultado, "Asignación eliminada.");
        if ("OK".equals(resultado)) {
            refrescarTrabajaEn();
            limpiarTrabajaEn();
        }
    }

    private void limpiarTrabajaEn() {
        txtHoras.setText("");
        cmbEmpleadoTrabaja.setEnabled(true);
        cmbProyectoTrabaja.setEnabled(true);
        editandoTrabaja = false;
        tablaTrabaja.clearSelection();
        actualizarTotalHoras();
    }

    private void cargarFilaTrabajaEn() {
        int fila = tablaTrabaja.getSelectedRow();
        if (fila < 0) {
            return;
        }

        String dni = valorComoTexto(tablaTrabaja.getValueAt(fila, 0));
        String numeroProyecto = valorComoTexto(
                tablaTrabaja.getValueAt(fila, 2));
        cmbEmpleadoTrabaja.setSelectedItem(dni);
        seleccionarProyecto(numeroProyecto);
        txtHoras.setText(valorComoTexto(tablaTrabaja.getValueAt(fila, 4)));

        cmbEmpleadoTrabaja.setEnabled(false);
        cmbProyectoTrabaja.setEnabled(false);
        editandoTrabaja = true;
        actualizarTotalHoras();
    }

    private void seleccionarProyecto(String numeroProyecto) {
        for (int i = 0; i < cmbProyectoTrabaja.getItemCount(); i++) {
            String item = cmbProyectoTrabaja.getItemAt(i);
            if (item.startsWith(numeroProyecto + " - ")) {
                cmbProyectoTrabaja.setSelectedIndex(i);
                return;
            }
        }
    }

    private void actualizarTotalHoras() {
        String dni = (String) cmbEmpleadoTrabaja.getSelectedItem();
        lblTotalHoras.setText(trabajaEnControlador.obtenerTotalHoras(dni));
    }

    private void agregarSubordinado() {
        String resultado = subordinadoControlador.agregar(
                (String) cmbEmpleadoSubordinado.getSelectedItem(),
                txtNombreSubordinado.getText(),
                (String) cmbSexo.getSelectedItem(),
                txtFechaNac.getText(),
                txtRelacion.getText());
        mostrarResultado(resultado, "Subordinado agregado.");
        if ("OK".equals(resultado)) {
            refrescarSubordinados();
            limpiarSubordinado();
        }
    }

    private void actualizarSubordinado() {
        if (!editandoSubordinado) {
            mostrarError("Seleccione un subordinado de la tabla.");
            return;
        }
        String resultado = subordinadoControlador.actualizar(
                (String) cmbEmpleadoSubordinado.getSelectedItem(),
                txtNombreSubordinado.getText(),
                (String) cmbSexo.getSelectedItem(),
                txtFechaNac.getText(),
                txtRelacion.getText());
        mostrarResultado(resultado, "Subordinado actualizado.");
        if ("OK".equals(resultado)) {
            refrescarSubordinados();
            limpiarSubordinado();
        }
    }

    private void eliminarSubordinado() {
        if (!editandoSubordinado) {
            mostrarError("Seleccione un subordinado de la tabla.");
            return;
        }
        String resultado = subordinadoControlador.eliminar(
                (String) cmbEmpleadoSubordinado.getSelectedItem(),
                txtNombreSubordinado.getText());
        mostrarResultado(resultado, "Subordinado eliminado.");
        if ("OK".equals(resultado)) {
            refrescarSubordinados();
            limpiarSubordinado();
        }
    }

    private void limpiarSubordinado() {
        txtNombreSubordinado.setText("");
        txtFechaNac.setText("");
        txtRelacion.setText("");
        cmbSexo.setSelectedItem("M");
        cmbEmpleadoSubordinado.setEnabled(true);
        txtNombreSubordinado.setEnabled(true);
        editandoSubordinado = false;
        tablaSubordinados.clearSelection();
    }

    private void cargarFilaSubordinado() {
        int fila = tablaSubordinados.getSelectedRow();
        if (fila < 0) {
            return;
        }

        cmbEmpleadoSubordinado.setSelectedItem(
                valorComoTexto(tablaSubordinados.getValueAt(fila, 0)));
        txtNombreSubordinado.setText(
                valorComoTexto(tablaSubordinados.getValueAt(fila, 1)));
        cmbSexo.setSelectedItem(
                valorComoTexto(tablaSubordinados.getValueAt(fila, 2)));
        txtFechaNac.setText(
                valorComoTexto(tablaSubordinados.getValueAt(fila, 3)));
        txtRelacion.setText(
                valorComoTexto(tablaSubordinados.getValueAt(fila, 5)));

        cmbEmpleadoSubordinado.setEnabled(false);
        txtNombreSubordinado.setEnabled(false);
        editandoSubordinado = true;
    }

    private void buscarVista() {
        String criterio = txtBuscarVista.getText().trim();
        if (criterio.isEmpty()) {
            refrescarVista();
            return;
        }
        establecerConsulta(modeloVista,
                trabajaEnDAO.obtenerConsultaVistaFiltrada(criterio));
    }

    private void refrescarTrabajaEn() {
        establecerConsulta(modeloTrabaja,
                trabajaEnDAO.obtenerConsultaTodos());
    }

    private void refrescarSubordinados() {
        establecerConsulta(modeloSubordinados,
                subordinadoDAO.obtenerConsultaTodos());
    }

    private void refrescarVista() {
        establecerConsulta(modeloVista,
                trabajaEnDAO.obtenerConsultaVista());
    }

    private void establecerConsulta(ResultSetTableModel modelo,
                                    String consulta) {
        if (modelo == null) {
            return;
        }
        try {
            modelo.establecerConsulta(consulta);
        } catch (SQLException e) {
            mostrarError("No se pudo refrescar la tabla: " + e.getMessage());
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
