package ru.rescuehub.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class Theme {
    public static final Color BG=new Color(243,247,247), SURFACE=Color.WHITE, INK=new Color(23,48,55), MUTED=new Color(101,124,130), TEAL=new Color(15,139,141), TEAL_DARK=new Color(10,104,108), LINE=new Color(220,231,231), AMBER=new Color(244,184,96), RED=new Color(191,76,76), GREEN=new Color(44,132,97);
    public static final Font BODY=new Font("Segoe UI",Font.PLAIN,14), BODY_BOLD=new Font("Segoe UI",Font.BOLD,14), TITLE=new Font("Segoe UI",Font.BOLD,25), SMALL=new Font("Segoe UI",Font.PLAIN,12);
    private Theme() { }
    public static JButton button(String text,boolean primary){JButton b=new JButton(text);b.setUI(new javax.swing.plaf.basic.BasicButtonUI());b.setOpaque(true);b.setContentAreaFilled(true);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setBorder(new EmptyBorder(10,16,10,16));b.setBackground(primary?TEAL:Color.WHITE);b.setForeground(primary?Color.WHITE:INK);if(!primary)b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),new EmptyBorder(9,15,9,15)));return b;}
    public static JLabel title(String text){JLabel l=new JLabel(text);l.setFont(TITLE);l.setForeground(INK);return l;}
    public static JPanel card(){JPanel p=new JPanel();p.setBackground(SURFACE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),new EmptyBorder(16,18,16,18)));return p;}
    public static void styleTable(JTable table){table.setFont(BODY);table.setForeground(INK);table.setBackground(Color.WHITE);table.setRowHeight(34);table.setSelectionBackground(new Color(215,241,238));table.setSelectionForeground(INK);table.setGridColor(LINE);table.setShowVerticalLines(false);table.getTableHeader().setFont(BODY_BOLD);table.getTableHeader().setBackground(new Color(235,243,242));table.getTableHeader().setForeground(INK);}
}
