package ru.rescuehub.view;

import ru.rescuehub.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

public class MatchesPanel extends JPanel {
    private final JTabbedPane tabs=new JTabbedPane();private final CandidateTable pending=new CandidateTable(),history=new CandidateTable();
    private final JLabel status=new JLabel("Выберите пару, чтобы сравнить признаки.");private final JPanel comparison=new JPanel(new GridLayout(1,2,12,0));
    private final JLabel breakdown=new JLabel(" ");private final JButton confirm=Theme.button("Подтвердить совпадение",true),reject=Theme.button("Отклонить",false);
    private Consumer<MatchView> onConfirm=v->{},onReject=v->{};private Runnable onRefresh=()->{};
    public MatchesPanel(){setOpaque(false);setLayout(new BorderLayout(0,14));JPanel heading=new JPanel(new BorderLayout());heading.setOpaque(false);JPanel titleBox=new JPanel();titleBox.setOpaque(false);titleBox.setLayout(new BoxLayout(titleBox,BoxLayout.Y_AXIS));titleBox.add(Theme.title("Проверка совпадений"));JLabel subtitle=new JLabel("Оценка объясняет совпавшие признаки — это не вероятность.");subtitle.setFont(Theme.BODY);subtitle.setForeground(Theme.MUTED);titleBox.add(Box.createVerticalStrut(5));titleBox.add(subtitle);JButton refresh=Theme.button("Обновить поиск",false);refresh.addActionListener(e->onRefresh.run());heading.add(titleBox,BorderLayout.WEST);heading.add(refresh,BorderLayout.EAST);add(heading,BorderLayout.NORTH);
        tabs.addTab("Кандидаты",pending);tabs.addTab("История",history);tabs.addChangeListener(e->{showSelected();updateButtons();});
        JPanel center=new JPanel(new BorderLayout(0,12));center.setOpaque(false);center.add(tabs,BorderLayout.NORTH);
        JPanel details=new JPanel(new BorderLayout(0,9));details.setOpaque(false);details.add(comparison,BorderLayout.CENTER);breakdown.setFont(Theme.BODY_BOLD);breakdown.setForeground(Theme.TEAL_DARK);details.add(breakdown,BorderLayout.SOUTH);center.add(details,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout());footer.setOpaque(false);status.setFont(Theme.SMALL);status.setForeground(Theme.MUTED);footer.add(status,BorderLayout.WEST);JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));buttons.setOpaque(false);confirm.addActionListener(e->{MatchView v=selected();if(v!=null&&JOptionPane.showConfirmDialog(this,"Подтвердить, что эти два объявления относятся к одному животному? Оба будут завершены, а конкурирующие пары отклонены.","Подтверждение пары",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)onConfirm.accept(v);});reject.addActionListener(e->{MatchView v=selected();if(v!=null)onReject.accept(v);});buttons.add(reject);buttons.add(confirm);footer.add(buttons,BorderLayout.EAST);center.add(footer,BorderLayout.SOUTH);add(center,BorderLayout.CENTER);
        pending.table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabs.getSelectedIndex()==0)showSelected();});history.table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabs.getSelectedIndex()==1)showSelected();});updateButtons();
    }
    public void setActions(Consumer<MatchView> onConfirm,Consumer<MatchView> onReject,Runnable onRefresh){this.onConfirm=onConfirm;this.onReject=onReject;this.onRefresh=onRefresh;}
    public void setPending(List<MatchView> rows){pending.setRows(rows);if(rows.isEmpty())status.setText("Подходящих кандидатов пока нет. Запустите поиск после добавления объявлений.");else status.setText("Ожидают решения: "+rows.size());showSelected();updateButtons();}
    public void setHistory(List<MatchView> rows){history.setRows(rows);}
    public void setBusy(boolean busy){setCursor(busy?Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR):Cursor.getDefaultCursor());if(busy)setMessage("Выполняем операцию…",false);confirm.setEnabled(!busy&&tabs.getSelectedIndex()==0&&selected()!=null);reject.setEnabled(!busy&&tabs.getSelectedIndex()==0&&selected()!=null);}
    public void setMessage(String text,boolean error){status.setText(text);status.setForeground(error?Theme.RED:Theme.MUTED);}
    private MatchView selected(){return tabs.getSelectedIndex()==0?pending.selected():history.selected();}
    private void updateButtons(){boolean active=tabs.getSelectedIndex()==0&&selected()!=null;confirm.setEnabled(active);reject.setEnabled(active);}
    private void showSelected(){MatchView v=selected();comparison.removeAll();if(v==null){JPanel empty=Theme.card();empty.add(new JLabel("Список пуст. Создайте объявления, чтобы подобрать пары."));comparison.add(empty);breakdown.setText(" ");comparison.revalidate();comparison.repaint();return;}
        comparison.add(reportCard("ПОТЕРЯЛОСЬ",v.lost()));comparison.add(reportCard("НАЙДЕНО",v.found()));MatchScore s=v.score();
        if(v.match().status()==MatchStatus.PENDING)breakdown.setText("Баллы: район "+s.districtPoints()+" + окрас "+s.colorPoints()+" + дата "+s.datePoints()+" + размер "+s.sizePoints()+" = "+v.match().score()+" / 100    ·    "+v.match().status().label());
        else breakdown.setText("Оценка при создании пары: "+v.match().score()+" / 100    ·    "+v.match().status().label());
        comparison.revalidate();comparison.repaint();updateButtons();}
    private JPanel reportCard(String caption,Report r){JPanel p=Theme.card();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel c=new JLabel(caption+" · №"+r.id());c.setFont(Theme.BODY_BOLD);c.setForeground(Theme.TEAL_DARK);p.add(c);p.add(Box.createVerticalStrut(10));addLine(p,"Животное",r.species().label()+", "+r.size().label());addLine(p,"Окрас / район",r.color().label()+" · "+r.district().label());addLine(p,"Дата",r.eventDate().toString());addLine(p,"Описание",r.description());addLine(p,"Учебный контакт",r.contact());addLine(p,"Статус",r.status().label());return p;}
    private void addLine(JPanel p,String name,String value){JLabel l=new JLabel("<html><b>"+name+":</b> "+escape(value)+"</html>");l.setFont(Theme.BODY);l.setForeground(Theme.INK);l.setBorder(BorderFactory.createEmptyBorder(3,0,3,0));p.add(l);}
    private String escape(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
    private static final class CandidateTable extends JPanel {
        final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Потерялось","Найдено","Совпадение","Решение"},0){@Override public boolean isCellEditable(int r,int c){return false;}};final JTable table=new JTable(model);final java.util.List<MatchView> rows=new ArrayList<>();
        CandidateTable(){setLayout(new BorderLayout());setBackground(Color.WHITE);Theme.styleTable(table);table.getColumnModel().getColumn(0).setMaxWidth(60);table.getColumnModel().getColumn(3).setMaxWidth(110);table.getColumnModel().getColumn(4).setMaxWidth(150);JScrollPane scroll=new JScrollPane(table);scroll.setPreferredSize(new Dimension(700,220));scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));add(scroll,BorderLayout.CENTER);}
        void setRows(List<MatchView> data){rows.clear();rows.addAll(data);model.setRowCount(0);for(MatchView v:data)model.addRow(new Object[]{v.match().id(),"№"+v.lost().id()+" · "+v.lost().species().label(),"№"+v.found().id()+" · "+v.found().species().label(),v.match().score()+" / 100",v.match().status().label()});if(!data.isEmpty())table.setRowSelectionInterval(0,0);}
        MatchView selected(){int row=table.getSelectedRow();return row<0?null:rows.get(table.convertRowIndexToModel(row));}
    }
}
