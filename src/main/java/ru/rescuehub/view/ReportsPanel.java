package ru.rescuehub.view;

import ru.rescuehub.model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

public class ReportsPanel extends JPanel {
    private final JTabbedPane tabs=new JTabbedPane();
    private final Listing lost=new Listing(),found=new Listing();
    private final JTextField search=new JTextField(18);
    private final JComboBox<String> district=new JComboBox<>(new String[]{"Все районы","Центральный","Северный","Южный","Восточный","Западный"});
    private final JComboBox<String> species=new JComboBox<>(new String[]{"Все виды","Собака","Кошка","Другое"});
    private final JComboBox<String> status=new JComboBox<>(new String[]{"Все статусы","Активно","Найдено","Архив"});
    private final JCheckBox newest=new JCheckBox("Сначала новые",true);
    private final JLabel message=new JLabel(" ");
    private final javax.swing.Timer searchTimer=new javax.swing.Timer(250,e->fireFilter());
    private Consumer<ReportFilter> onFilter=f->{}; private Runnable onCreate=()->{};
    private Consumer<Report> onOpen=r->{}; private Consumer<Report> onArchive=r->{}; private Consumer<Report> onFind=r->{};
    public ReportsPanel(){setOpaque(false);setLayout(new BorderLayout(0,14));
        JPanel head=new JPanel(new BorderLayout());head.setOpaque(false);JPanel h=new JPanel();h.setOpaque(false);h.setLayout(new BoxLayout(h,BoxLayout.Y_AXIS));h.add(Theme.title("Каталог объявлений"));JLabel sub=new JLabel("Фильтруйте список и открывайте карточки для подробностей.");sub.setFont(Theme.BODY);sub.setForeground(Theme.MUTED);h.add(Box.createVerticalStrut(5));h.add(sub);JButton create=Theme.button("＋ Новое объявление",true);create.addActionListener(e->onCreate.run());head.add(h,BorderLayout.WEST);head.add(create,BorderLayout.EAST);add(head,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12));body.setOpaque(false);
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));filters.setOpaque(false);search.setToolTipText("Поиск по описанию");search.setFont(Theme.BODY);search.setPreferredSize(new Dimension(220,36));filters.add(search);filters.add(district);filters.add(species);filters.add(status);filters.add(newest);body.add(filters,BorderLayout.NORTH);
        tabs.addTab("Потерялись",lost);tabs.addTab("Найдены",found);tabs.addChangeListener(e->fireFilter());body.add(tabs,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());bottom.setOpaque(false);message.setFont(Theme.SMALL);message.setForeground(Theme.MUTED);bottom.add(message,BorderLayout.WEST);JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));actions.setOpaque(false);
        JButton open=Theme.button("Подробнее / изменить",false),find=Theme.button("Найти совпадения",false),archive=Theme.button("Архивировать",false);
        open.addActionListener(e->{Report r=selected();if(r!=null)onOpen.accept(r);else setMessage("Сначала выберите объявление",true);});
        find.addActionListener(e->{Report r=selected();if(r!=null)onFind.accept(r);else setMessage("Сначала выберите активное объявление",true);});
        archive.addActionListener(e->{Report r=selected();if(r!=null)onArchive.accept(r);else setMessage("Сначала выберите объявление",true);});
        actions.add(open);actions.add(find);actions.add(archive);bottom.add(actions,BorderLayout.EAST);body.add(bottom,BorderLayout.SOUTH);add(body,BorderLayout.CENTER);
        searchTimer.setRepeats(false);search.getDocument().addDocumentListener((SimpleDocumentListener)()->{searchTimer.restart();});
        district.addActionListener(e->fireFilter());species.addActionListener(e->fireFilter());status.addActionListener(e->fireFilter());newest.addActionListener(e->fireFilter());
    }
    public void setActions(Consumer<ReportFilter> onFilter,Runnable onCreate,Consumer<Report> onOpen,Consumer<Report> onArchive,Consumer<Report> onFind){this.onFilter=onFilter;this.onCreate=onCreate;this.onOpen=onOpen;this.onArchive=onArchive;this.onFind=onFind;}
    public void setRows(ReportKind kind,List<Report> rows){Listing listing=kind==ReportKind.LOST?lost:found;listing.setRows(rows);if(rows.isEmpty())setMessage("Объявлений по выбранным условиям нет",false);else setMessage("Записей: "+rows.size(),false);}
    public void setBusy(boolean busy){setCursor(busy?Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR):Cursor.getDefaultCursor());if(busy)setMessage("Загружаем объявления…",false);}
    public void setMessage(String text,boolean error){message.setText(text);message.setForeground(error?Theme.RED:Theme.MUTED);}
    private Report selected(){return (tabs.getSelectedIndex()==0?lost:found).selected();}
    private void fireFilter(){ReportKind kind=tabs.getSelectedIndex()==0?ReportKind.LOST:ReportKind.FOUND;int d=district.getSelectedIndex(),sp=species.getSelectedIndex(),st=status.getSelectedIndex();onFilter.accept(new ReportFilter(kind,search.getText(),d==0?null:District.values()[d-1],sp==0?null:AnimalSpecies.values()[sp-1],st==0?null:ReportStatus.values()[st-1],newest.isSelected()));}
    @FunctionalInterface private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {void changed();default void insertUpdate(javax.swing.event.DocumentEvent e){changed();}default void removeUpdate(javax.swing.event.DocumentEvent e){changed();}default void changedUpdate(javax.swing.event.DocumentEvent e){changed();}}
    private static final class Listing extends JPanel {
        private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Дата","Вид","Размер","Окрас","Район","Статус","Описание"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
        private final JTable table=new JTable(model);private final Map<Long,Report> byId=new HashMap<>();
        Listing(){setLayout(new BorderLayout());setBackground(Color.WHITE);Theme.styleTable(table);table.getColumnModel().getColumn(0).setMinWidth(0);table.getColumnModel().getColumn(0).setMaxWidth(0);table.getColumnModel().getColumn(0).setPreferredWidth(0);table.getColumnModel().getColumn(7).setPreferredWidth(390);JScrollPane scroll=new JScrollPane(table);scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));add(scroll,BorderLayout.CENTER);table.addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){if(e.getClickCount()==2) fireOpen();}});}
        private void fireOpen(){Report r=selected();if(r!=null){for(Component c=getParent();c!=null;c=c.getParent())if(c instanceof ReportsPanel panel){panel.onOpen.accept(r);break;}}}
        void setRows(List<Report> rows){model.setRowCount(0);byId.clear();for(Report r:rows){byId.put(r.id(),r);model.addRow(new Object[]{r.id(),r.eventDate(),r.species().label(),r.size().label(),r.color().label(),r.district().label(),r.status().label(),r.description()});}}
        Report selected(){int row=table.getSelectedRow();if(row<0)return null;return byId.get(((Number)model.getValueAt(table.convertRowIndexToModel(row),0)).longValue());}
    }
}
