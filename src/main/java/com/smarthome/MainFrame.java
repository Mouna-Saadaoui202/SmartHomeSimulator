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
        initUI();
        initApp();
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    /* ================= APP LOGIC ================= */

   private void initApp() {
    home = new Home();
    controller = new CentralController(home);

    addRoomWithDefaults("Living Room");
    addRoomWithDefaults("Bedroom");

    // 🚶 Motion → Lights
    controller.addRule(new AutomationRule(
            "Motion -> Lights",
            ctrl -> ctrl.listAllDevices().stream()
                    .anyMatch(d -> d instanceof MotionSensor
                            && ((MotionSensor) d).isMotionDetected()),
            ctrl -> ctrl.listAllDevices().stream()
                    .filter(d -> d instanceof Light)
                    .forEach(SmartDevice::turnOn)
    ));

    // 🌡️ High Temperature → Alarm
    controller.addRule(new AutomationRule(
            "High Temp → Alarm",
            ctrl -> ctrl.listAllDevices().stream()
                    .anyMatch(d -> d instanceof Thermostat
                            && ((Thermostat) d).exceedsLimit()),
            ctrl -> ctrl.listAllDevices().stream()
                    .filter(d -> d instanceof Alarm)
                    .forEach(d -> {
                        Alarm a = (Alarm) d;
                        a.arm();
                        a.trigger();
                    })
    ));
}

    private void addRoomWithDefaults(String name) {
        Room r = new Room("r" + (roomListModel.size() + 1), name);
        r.addDevice(new Light(name + " Light", 50));
        r.addDevice(new Thermostat(name + " Thermostat", 21));
        r.addDevice(new MotionSensor(name + " Motion"));
        r.addDevice(new Alarm(name + " Alarm"));
        r.addDevice(new SmartTV(name + " TV"));
        home.addRoom(r);
        roomListModel.addElement(r);
        safeLog("Added room: " + name);
    }

    /* ================= UI ================= */

    private void initUI() {
        setLayout(new BorderLayout());

        /* ---------- LEFT : ROOMS ---------- */
        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.setBorder(new EmptyBorder(10, 10, 10, 10));
        left.setPreferredSize(new Dimension(220, 0));
        left.add(header("Rooms"), BorderLayout.NORTH);

        jListRooms = new JList<>(roomListModel);
        left.add(new JScrollPane(jListRooms), BorderLayout.CENTER);

        JButton btnAddRoom = new JButton("Add Room");
        btnAddRoom.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Room name:");
            if (name != null && !name.trim().isEmpty())
                addRoomWithDefaults(name.trim());
        });
        left.add(btnAddRoom, BorderLayout.SOUTH);
        add(left, BorderLayout.WEST);

        /* ---------- CENTER : DEVICES ---------- */
        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.setBorder(new EmptyBorder(10, 10, 10, 10));
        center.add(header("Devices"), BorderLayout.NORTH);

        jListDevices = new JList<>(deviceListModel);
        center.add(new JScrollPane(jListDevices), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(3, 3, 8, 8));

        JButton bAddLight = new JButton("Add Light");
        JButton bAddThermo = new JButton("Add Thermostat");
        JButton bAddAlarm = new JButton("Add Alarm");
        JButton bAddTV = new JButton("Add Smart TV");
        JButton bOn = new JButton("Turn ON");
        JButton bOff = new JButton("Turn OFF");
        JButton bMotion = new JButton("Simulate Motion");
        JButton bPower = new JButton("Total Power");
        JButton bArmAlarm = new JButton("Arm/Disarm Alarm");

        // ➕ ADD DEVICES
        bAddLight.addActionListener(e -> addDevice(new Light("New Light", 50)));
        bAddThermo.addActionListener(e -> addDevice(new Thermostat("New Thermostat", 21)));
        bAddAlarm.addActionListener(e -> addDevice(new Alarm("New Alarm")));
        bAddTV.addActionListener(e -> addDevice(new SmartTV("New TV")));

        // 🔘 POWER
        bOn.addActionListener(e -> toggle(true));
        bOff.addActionListener(e -> toggle(false));

        // 🚶 MOTION
        bMotion.addActionListener(e -> {
            SmartDevice d = jListDevices.getSelectedValue();
            if (d instanceof MotionSensor) {
                ((MotionSensor) d).detectMotion();
                controller.evaluateRules();
                refreshDevices();
                updateDetails(d);
                safeLog("Motion detected");
            }
        });

        // ⚡ POWER USAGE
        bPower.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        String.format("Total power: %.2f W",
                                controller.getTotalPowerUsage()))
        );

        // 🚨 ALARM ARM
        bArmAlarm.addActionListener(e -> {
            SmartDevice d = jListDevices.getSelectedValue();
            if (d instanceof Alarm) {
                Alarm a = (Alarm) d;
                if (a.isArmed()) a.disarm();
                else a.arm();
                updateDetails(a);
            }
        });

        actions.add(bAddLight);
        actions.add(bAddThermo);
        actions.add(bAddAlarm);
        actions.add(bAddTV);
        actions.add(bOn);
        actions.add(bOff);
        actions.add(bMotion);
        actions.add(bPower);
        actions.add(bArmAlarm);

        center.add(actions, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        /* ---------- RIGHT : DETAILS ---------- */
        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.setBorder(new EmptyBorder(10, 10, 10, 10));
        right.setPreferredSize(new Dimension(350, 0));
        right.add(header("Details"), BorderLayout.NORTH);

        txtDetails = new JTextArea();
        txtDetails.setEditable(false);
        txtDetails.setLineWrap(true);
        right.add(new JScrollPane(txtDetails), BorderLayout.CENTER);

        sliderLabel = new JLabel("", SwingConstants.CENTER);
        slider = new JSlider();
        slider.setVisible(false);

        slider.addChangeListener(e -> {
            if (slider.getValueIsAdjusting()) return;
            SmartDevice d = jListDevices.getSelectedValue();
            if (d instanceof Light)
                ((Light) d).setBrightness(slider.getValue());
            else if (d instanceof Thermostat) {
                ((Thermostat) d).setTemperature(slider.getValue());
                controller.evaluateRules(); // 🔥 AUTO ALARM
            } else if (d instanceof SmartTV)
                ((SmartTV) d).setVolume(slider.getValue());

            updateDetails(d);
            refreshDevices();
        });

        JPanel sliderPanel = new JPanel(new BorderLayout());
        sliderPanel.add(sliderLabel, BorderLayout.NORTH);
        sliderPanel.add(slider, BorderLayout.CENTER);
        right.add(sliderPanel, BorderLayout.SOUTH);

        add(right, BorderLayout.EAST);

        /* ---------- LOG ---------- */
        txtLog = new JTextArea(5, 20);
        txtLog.setEditable(false);
        add(new JScrollPane(txtLog), BorderLayout.SOUTH);

        /* ---------- LISTENERS ---------- */
        jListRooms.addListSelectionListener(e -> {
            deviceListModel.clear();
            Room r = jListRooms.getSelectedValue();
            if (r != null) r.getDevices().forEach(deviceListModel::addElement);
        });

        jListDevices.addListSelectionListener(e -> {
            SmartDevice d = jListDevices.getSelectedValue();
            updateDetails(d);
            configureSlider(d);
        });
    }

    /* ================= HELPERS ================= */

    private void addDevice(SmartDevice d) {
        Room r = jListRooms.getSelectedValue();
        if (r == null) return;
        r.addDevice(d);
        deviceListModel.addElement(d);
        safeLog("Added " + d.getName());
    }

    private void toggle(boolean on) {
        SmartDevice d = jListDevices.getSelectedValue();
        if (d == null) return;
        if (on) d.turnOn(); else d.turnOff();
        updateDetails(d);
        refreshDevices();
    }

    private void updateDetails(SmartDevice d) {
        if (d == null) txtDetails.setText("");
        else txtDetails.setText(d.getDeviceType() + "\n" + d.getDetails());
    }

    private void configureSlider(SmartDevice d) {
        slider.setVisible(false);
        if (d instanceof Light) {
            sliderLabel.setText("Brightness");
            slider.setMinimum(0);
            slider.setMaximum(100);
            slider.setValue(((Light) d).getBrightness());
            slider.setVisible(true);
        } else if (d instanceof Thermostat) {
            sliderLabel.setText("Temperature");
            slider.setMinimum(10);
            slider.setMaximum(30);
            slider.setValue((int) ((Thermostat) d).getTemperature());
            slider.setVisible(true);
        } else if (d instanceof SmartTV) {
            sliderLabel.setText("Volume");
            slider.setMinimum(0);
            slider.setMaximum(100);
            slider.setValue(((SmartTV) d).getVolume());
            slider.setVisible(true);
        }
    }

    private JLabel header(String t) {
        JLabel l = new JLabel(t, SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
        return l;
    }

    private void safeLog(String s) {
        txtLog.append("[" + LocalDateTime.now().withNano(0) + "] " + s + "\n");
    }

    private void refreshDevices() {
        jListDevices.repaint();
    }
}


