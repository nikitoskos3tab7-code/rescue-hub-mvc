package ru.rescuehub.view;

import ru.rescuehub.model.DashboardStats;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private final JLabel lostValue=value(),foundValue=value(),pendingValue=value(),resolvedValue=value();
    private final JLabel message=new JLabel("Подсчитываем показатели…");
    private Runnable onNew=()->{},onReports=()->{},onMatches=()->{};
    public DashboardPanel(){setOpaque(false);setLayout(new BorderLayout(0,20));
        JPanel intro=new JPanel(new BorderLayout());intro.setOpaque(false);JPanel text=new JPanel();text.setOpaque(false);text.setLayout(new BoxLayout(text,BoxLayout.Y_AXIS));
        text.add(Theme.title("Помогаем найти дорогу домой"));JLabel blurb=new JLabel("Объявления, прозрачный подбор совпадений и история решений — в одном месте.");blurb.setFont(Theme.BODY);blurb.setForeground(Theme.MUTED);text.add(Box.createVerticalStrut(7));text.add(blurb);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));actions.setOpaque(false);JButton newReport=Theme.button("＋ Новое объявление",true);JButton reports=Theme.button("Каталог",false);newReport.addActionListener(e->onNew.run());reports.addActionListener(e->onReports.run());actions.add(reports);actions.add(newReport);intro.add(text,BorderLayout.WEST);intro.add(actions,BorderLayout.EAST);add(intro,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(0,15));center.setOpaque(false);
        JPanel tiles=new JPanel(new GridLayout(1,4,14,14));tiles.setOpaque(false);tiles.add(tile("Активные потерянные",lostValue,"Объявления LOST"));tiles.add(tile("Активные найденные",foundValue,"Объявления FOUND"));tiles.add(tile("Ожидают проверки",pendingValue,"Кандидаты от 50 баллов"));tiles.add(tile("Завершённые пары",resolvedValue,"Подтверждённые совпадения"));center.add(tiles,BorderLayout.NORTH);
        JPanel guide=Theme.card();guide.setLayout(new BorderLayout(15,0));JPanel copy=new JPanel();copy.setOpaque(false);copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));JLabel h=new JLabel("Рабочая очередь волонтёра");h.setFont(new Font("Segoe UI",Font.BOLD,20));h.setForeground(Theme.INK);JLabel p=new JLabel("Сначала заполните объявления, затем откройте совпадения и сравните признаки животных.");p.setFont(Theme.BODY);p.setForeground(Theme.MUTED);copy.add(h);copy.add(Box.createVerticalStrut(8));copy.add(p);message.setFont(Theme.SMALL);message.setForeground(Theme.MUTED);copy.add(Box.createVerticalStrut(12));copy.add(message);JButton open=Theme.button("Открыть совпадения",false);open.addActionListener(e->onMatches.run());guide.add(copy,BorderLayout.CENTER);guide.add(open,BorderLayout.EAST);center.add(guide,BorderLayout.CENTER);add(center,BorderLayout.CENTER);
    }
    private JPanel tile(String title,JLabel number,String hint){JPanel p=Theme.card();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel t=new JLabel(title);t.setFont(Theme.BODY_BOLD);t.setForeground(Theme.MUTED);number.setAlignmentX(LEFT_ALIGNMENT);p.add(t);p.add(Box.createVerticalStrut(10));p.add(number);JLabel h=new JLabel(hint);h.setFont(Theme.SMALL);h.setForeground(Theme.MUTED);p.add(Box.createVerticalStrut(5));p.add(h);return p;}
    private static JLabel value(){JLabel l=new JLabel("—");l.setFont(new Font("Segoe UI",Font.BOLD,34));l.setForeground(Theme.TEAL_DARK);return l;}
    public void setStats(DashboardStats s){lostValue.setText(Long.toString(s.activeLost()));foundValue.setText(Long.toString(s.activeFound()));pendingValue.setText(Long.toString(s.pendingMatches()));resolvedValue.setText(Long.toString(s.resolvedPairs()));message.setText("Сводка обновлена из локальной базы данных");}
    public void setMessage(String text,boolean error){message.setText(text);message.setForeground(error?Theme.RED:Theme.MUTED);}
    public void setActions(Runnable onNew,Runnable onReports,Runnable onMatches){this.onNew=onNew;this.onReports=onReports;this.onMatches=onMatches;}
}
