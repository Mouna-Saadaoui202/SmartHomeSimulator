package com.smarthome;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;

public class MainFrame extends JFrame {
    private Home home;
    private CentralController controller;

    private final DefaultListModel<Room> roomListModel = new DefaultListModel<>();
    private final DefaultListModel<SmartDevice> deviceListModel = new DefaultListModel<>();

    private JList<Room> jListRooms;
    private JList<SmartDevice> jListDevices;

    private JTextArea txtDetails;
    private JTextArea txtLog;

    private JSlider slider;
    private JLabel sliderLabel;

    public MainFrame() {
        super("Smart Home Simulator");
        initUI();   // build UI before populating
        initApp();  // populate data + controller
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void initApp() {
        home = new Home();
        controller = new CentralController(home);

        addRoomWithDefaultDevices("Living Room");
        addRoomWithDefaultDevices("Bedroom");

        // Rule: motion -> turn on lights
        AutomationRule rule = new AutomationRule(
                "Motion -> Lights",
                ctrl -> ctrl.listAllDevices().stream().anyMatch(d -> d instanceof MotionSensor && ((MotionSensor)d).isMotionDetected()),
                ctrl -> ctrl.listAllDevices().stream().filter(d -> d instanceof Light).forEach(SmartDevice::turnOn)
        );
        controller.addRule(rule);
    }

    private void addRoomWithDefaultDevices(String name) {
        Room r = new Room("r" + (roomListModel.getSize() + 1), name);
        r.addDevice(new Light(name + " Light", 50));
        r.addDevice(new MotionSensor(name + " Motion"));
        r.addDevice(new Thermostat(name + " Thermostat", 21.0));
        home.addRoom(r);
        roomListModel.addElement(r);
        safeLog("Added room: " + name);
    }

    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // LEFT: Rooms
        JPanel left = new GradientPanel(new Color(245,245,248), new Color(230,235,245));
        left.setLayout(new BorderLayout(6,6));
        left.setBorder(new EmptyBorder(10,10,10,10));
        left.setPreferredSize(new Dimension(240, getHeight()));

        JLabel lblRooms = headerLabel("Rooms");
        left.add(lblRooms, BorderLayout.NORTH);

        jListRooms = new JList<>(roomListModel);
        jListRooms.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jListRooms.setFont(new Font("SansSerif", Font.PLAIN, 13));
        left.add(new JScrollPane(jListRooms), BorderLayout.CENTER);

        JButton btnAddRoom = styledButton("＋ Add Room", new Color(200,230,255));
        btnAddRoom.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Room name:");
            if (name != null && !name.trim().isEmpty()) addRoomWithDefaultDevices(name.trim());
        });
        left.add(btnAddRoom, BorderLayout.SOUTH);

        add(left, BorderLayout.WEST);

        // CENTER: Devices
        JPanel center = new GradientPanel(new Color(250,250,250), new Color(240,255,240));
        center.setLayout(new BorderLayout(6,6));
        center.setBorder(new EmptyBorder(10,10,10,10));

        center.add(headerLabel("Devices"), BorderLayout.NORTH);

        jListDevices = new JList<>(deviceListModel);
        jListDevices.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jListDevices.setFont(new Font("SansSerif", Font.PLAIN, 13));
        center.add(new JScrollPane(jListDevices), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2,3,8,8));
        actions.setOpaque(false);

        JButton bAddLight = styledButton("＋ Light", new Color(220,255,220));
        bAddLight.addActionListener(e -> {
            Room r = jListRooms.getSelectedValue();
            if (r == null) { JOptionPane.showMessageDialog(this, "Select a room first."); return; }
            String n = JOptionPane.showInputDialog(this, "Light name:");
            if (n != null && !n.trim().isEmpty()) {
                Light l = new Light(n.trim(), 50);
                r.addDevice(l); deviceListModel.addElement(l);
                safeLog("Added light: " + l.getName() + " to " + r.getName());
            }
        });

        JButton bAddThermo = styledButton("＋ Thermostat", new Color(255,245,200));
        bAddThermo.addActionListener(e -> {
            Room r = jListRooms.getSelectedValue();
            if (r == null) { JOptionPane.showMessageDialog(this, "Select a room first."); return; }
            String n = JOptionPane.showInputDialog(this, "Thermostat name:");
            if (n != null && !n.trim().isEmpty()) {
                Thermostat t = new Thermostat(n.trim(), 21.0);
                r.addDevice(t); deviceListModel.addElement(t);
                safeLog("Added thermostat: " + t.getName() + " to " + r.getName());
            }
        });

        JButton bOn = styledButton("Turn ON", new Color(200,255,220));
        bOn.addActionListener(e -> { SmartDevice d = jListDevices.getSelectedValue(); if (d != null) { d.turnOn(); updateDetailsSafe(d); safeLog("Turned ON: " + d.getName()); } });

        JButton bOff = styledButton("Turn OFF", new Color(255,220,220));
        bOff.addActionListener(e -> { SmartDevice d = jListDevices.getSelectedValue(); if (d != null) { d.turnOff(); updateDetailsSafe(d); safeLog("Turned OFF: " + d.getName()); } });

        JButton bMotion = styledButton("Simulate Motion", new Color(220,220,255));
        bMotion.addActionListener(e -> {
            SmartDevice d = jListDevices.getSelectedValue();
            if (d instanceof MotionSensor) {
                ((MotionSensor)d).detectMotion();
                updateDetailsSafe(d);
                safeLog("Motion detected on " + d.getName());
                controller.evaluateRules();
                refreshDeviceListPreserveSelection();
            } else JOptionPane.showMessageDialog(this, "Select a motion sensor.");
        });

        JButton bPower = styledButton("Total Power", new Color(230,220,255));
        bPower.addActionListener(e -> JOptionPane.showMessageDialog(this,
                String.format("Total estimated power usage: %.2f W", controller.getTotalPowerUsage()),
                "Power", JOptionPane.INFORMATION_MESSAGE));

        actions.add(bAddLight); actions.add(bAddThermo); actions.add(bOn);
        actions.add(bOff); actions.add(bMotion); actions.add(bPower);

        center.add(actions, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // RIGHT: details + slider
        JPanel right = new GradientPanel(new Color(255,250,245), new Color(255,235,225));
        right.setLayout(new BorderLayout(6,6));
        right.setBorder(new EmptyBorder(10,10,10,10));
        right.setPreferredSize(new Dimension(380, getHeight()));

        right.add(headerLabel("Device Details"), BorderLayout.NORTH);

        txtDetails = new JTextArea();
        txtDetails.setEditable(false);
        txtDetails.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtDetails.setLineWrap(true);
        txtDetails.setWrapStyleWord(true);
        txtDetails.setBackground(new Color(255,255,250));
        right.add(new JScrollPane(txtDetails), BorderLayout.CENTER);

        JPanel sPanel = new JPanel(new BorderLayout(4,4));
        sPanel.setOpaque(false);
        sliderLabel = new JLabel("Adjust", SwingConstants.CENTER);
        sliderLabel.setFont(sliderLabel.getFont().deriveFont(Font.BOLD, 12f));
        slider = new JSlider();
        slider.setVisible(false);
        slider.addChangeListener(e -> {
            SmartDevice d = jListDevices.getSelectedValue();
            if (d == null) return;
            if (slider.getValueIsAdjusting()) return;
            if (d instanceof Light) {
                ((Light)d).setBrightness(slider.getValue());
                updateDetailsSafe(d);
                safeLog("Brightness " + slider.getValue() + "% -> " + d.getName());
            } else if (d instanceof Thermostat) {
                ((Thermostat)d).setTemperature(slider.getValue());
                updateDetailsSafe(d);
                safeLog("Temperature " + slider.getValue() + "°C -> " + d.getName());
            }
        });
        sPanel.add(sliderLabel, BorderLayout.NORTH);
        sPanel.add(slider, BorderLayout.CENTER);
        right.add(sPanel, BorderLayout.SOUTH);

        // log area at very bottom (global)
        txtLog = new JTextArea(7, 20);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logPane = new JScrollPane(txtLog);
        logPane.setPreferredSize(new Dimension(980, 120));
        add(logPane, BorderLayout.SOUTH);

        // LISTENERS
        jListRooms.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Room r = jListRooms.getSelectedValue();
                deviceListModel.clear();
                if (r != null) for (SmartDevice sd : r.getDevices()) deviceListModel.addElement(sd);
                txtDetails.setText("");
                slider.setVisible(false);
                sliderLabel.setText("Adjust");
            }
        });

        jListDevices.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                SmartDevice s = jListDevices.getSelectedValue();
                updateDetailsSafe(s);
                if (s instanceof Light) {
                    slider.setVisible(true);
                    sliderLabel.setText("Brightness (%)");
                    slider.setMinimum(0);
                    slider.setMaximum(100);
                    slider.setValue(((Light)s).getBrightness());
                } else if (s instanceof Thermostat) {
                    slider.setVisible(true);
                    sliderLabel.setText("Temperature (°C)");
                    slider.setMinimum(10);
                    slider.setMaximum(30);
                    slider.setValue((int)((Thermostat)s).getTemperature());
                } else {
                    slider.setVisible(false);
                    sliderLabel.setText("Adjust");
                }
            }
        });

        add(right, BorderLayout.EAST);
    }

    private JLabel headerLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
        return l;
    }

    private JButton styledButton(String text, Color base) {
        JButton b = new JButton(text);
        b.setBackground(base);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createLineBorder(new Color(200,200,200)));
        b.setFocusPainted(false);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { b.setBackground(base.darker()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { b.setBackground(base); }
        });
        return b;
    }

    private void updateDetailsSafe(SmartDevice d) {
        if (d == null) { if (txtDetails != null) txtDetails.setText(""); return; }
        if (txtDetails != null) txtDetails.setText(d.getDeviceType() + " - " + d.getName() + "\n" + d.getDetails());
    }

    private void safeLog(String s) {
        if (txtLog != null) txtLog.append("[" + LocalDateTime.now().withNano(0) + "] " + s + "\n");
    }

    private void refreshDeviceListPreserveSelection() {
        Room selRoom = jListRooms.getSelectedValue();
        SmartDevice selDevice = jListDevices.getSelectedValue();
        deviceListModel.clear();
        if (selRoom != null) {
            for (SmartDevice d : selRoom.getDevices()) deviceListModel.addElement(d);
            if (selDevice != null && selRoom.getDevices().contains(selDevice))
                jListDevices.setSelectedValue(selDevice, true);
        }
    }

    private static class GradientPanel extends JPanel {
        private final Color c1, c2;
        public GradientPanel(Color c1, Color c2) { this.c1 = c1; this.c2 = c2; setOpaque(true); }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setPaint(new GradientPaint(0,0, c1, 0, getHeight(), c2));
            g2.fillRect(0,0,getWidth(),getHeight());
        }
    }
}






















