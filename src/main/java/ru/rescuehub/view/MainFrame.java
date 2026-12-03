package ru.rescuehub.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    public enum Page { DASHBOARD, REPORTS, MATCHES }
    private final CardLayout cards=new CardLayout();
    private final JPanel content=new JPanel(cards);
    private final DashboardPanel dashboard=new DashboardPanel();
    private final ReportsPanel reports=new ReportsPanel();
    private final MatchesPanel matches=new MatchesPanel();
    private final JButton[] nav=new JButton[3];

    public MainFrame(){
        super("RESCUE HUB — центр помощи животным");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);setMinimumSize(new Dimension(960,620));setSize(1240,790);setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);setLayout(new BorderLayout());
        add(buildHeader(),BorderLayout.NORTH);
        content.setBackground(Theme.BG);content.setBorder(new EmptyBorder(24,30,28,30));
        content.add(dashboard,Page.DASHBOARD.name());content.add(reports,Page.REPORTS.name());content.add(matches,Page.MATCHES.name());
        add(content,BorderLayout.CENTER);showPage(Page.DASHBOARD);
    }
    private JComponent buildHeader(){
        JPanel root=new JPanel(new BorderLayout());root.setBackground(Color.WHITE);root.setBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.LINE));
        JPanel inner=new JPanel(new BorderLayout());inner.setOpaque(false);inner.setBorder(new EmptyBorder(13,30,13,30));
        JLabel brand=new JLabel("✦  RESCUE HUB");brand.setFont(new Font("Segoe UI",Font.BOLD,18));brand.setForeground(Theme.TEAL_DARK);
        JLabel sub=new JLabel("ВОЛОНТЁРСКИЙ ЦЕНТР · УЧЕБНЫЙ ПРОЕКТ");sub.setFont(new Font("Segoe UI",Font.PLAIN,10));sub.setForeground(Theme.MUTED);
        JPanel brandBox=new JPanel();brandBox.setOpaque(false);brandBox.setLayout(new BoxLayout(brandBox,BoxLayout.Y_AXIS));brandBox.add(brand);brandBox.add(sub);
        JPanel menu=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));menu.setOpaque(false);
        String[] titles={"Сводка","Объявления","Совпадения"};Page[] pages=Page.values();
        for(int i=0;i<3;i++){final Page page=pages[i];JButton b=new JButton(titles[i]);b.setFont(Theme.BODY_BOLD);b.setFocusPainted(false);b.setBorder(new EmptyBorder(9,14,9,14));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->showPage(page));nav[i]=b;menu.add(b);}
        inner.add(brandBox,BorderLayout.WEST);inner.add(menu,BorderLayout.EAST);root.add(inner,BorderLayout.CENTER);return root;
    }
    public void showPage(Page page){cards.show(content,page.name());for(int i=0;i<nav.length;i++){boolean active=Page.values()[i]==page;nav[i].setBackground(active?new Color(220,242,240):Color.WHITE);nav[i].setForeground(active?Theme.TEAL_DARK:Theme.INK);}}
    public DashboardPanel dashboard(){return dashboard;} public ReportsPanel reports(){return reports;} public MatchesPanel matches(){return matches;}
}
