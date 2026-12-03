package ru.rescuehub.view;

import ru.rescuehub.model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;

public class ReportForm extends JDialog {
    private final JComboBox<ReportKind> kind=new JComboBox<>(ReportKind.values());
    private final JComboBox<AnimalSpecies> species=new JComboBox<>(AnimalSpecies.values());
    private final JComboBox<AnimalSize> size=new JComboBox<>(AnimalSize.values());
    private final JComboBox<AnimalColor> color=new JComboBox<>(AnimalColor.values());
    private final JComboBox<District> district=new JComboBox<>(District.values());
    private final JTextField date=new JTextField(10),contact=new JTextField(28);
    private final JTextArea description=new JTextArea(5,28);
    private final JLabel error=new JLabel(" ");private final JButton save=Theme.button("Сохранить объявление",true);
    private final Long id;private final Consumer<ReportInput> onSave;
    public ReportForm(Window owner,Report existing,Consumer<ReportInput> onSave){
        super(owner,existing==null?"Новое объявление":"Карточка объявления",ModalityType.APPLICATION_MODAL);this.id=existing==null?null:existing.id();this.onSave=onSave;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);setMinimumSize(new Dimension(620,560));setSize(690,650);setLocationRelativeTo(owner);getContentPane().setBackground(Theme.BG);
        JPanel root=new JPanel(new BorderLayout(0,15));root.setOpaque(false);root.setBorder(new EmptyBorder(22,24,20,24));
        JPanel heading=new JPanel();heading.setOpaque(false);heading.setLayout(new BoxLayout(heading,BoxLayout.Y_AXIS));JLabel title=Theme.title(existing==null?"Новое объявление":"Сведения о животном");JLabel subtitle=new JLabel(existing==null?"Заполните признаки животного и учебный контакт.":"Статус: "+existing.status().label()+" · ID "+existing.id());subtitle.setForeground(Theme.MUTED);subtitle.setFont(Theme.BODY);heading.add(title);heading.add(Box.createVerticalStrut(5));heading.add(subtitle);root.add(heading,BorderLayout.NORTH);
        JPanel fields=new JPanel(new GridBagLayout());fields.setOpaque(false);GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(5,6,8,6);c.fill=GridBagConstraints.HORIZONTAL;c.weightx=1;
        addField(fields,c,0,0,"Тип объявления",kind);addField(fields,c,1,0,"Вид животного",species);addField(fields,c,0,1,"Размер",size);addField(fields,c,1,1,"Окрас",color);addField(fields,c,0,2,"Район",district);addField(fields,c,1,2,"Дата происшествия (ГГГГ-ММ-ДД)",date);
        JScrollPane descScroll=new JScrollPane(description);descScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));description.setLineWrap(true);description.setWrapStyleWord(true);description.setFont(Theme.BODY);
        addField(fields,c,0,3,"Описание (10–500 символов)",descScroll,2);addField(fields,c,0,4,"Учебный контакт (3–80 символов)",contact,2);root.add(fields,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout());footer.setOpaque(false);error.setFont(Theme.SMALL);error.setForeground(Theme.RED);JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));buttons.setOpaque(false);JButton cancel=Theme.button("Закрыть",false);cancel.addActionListener(e->dispose());save.addActionListener(e->submit());if(existing!=null&&existing.status()!=ReportStatus.OPEN){save.setEnabled(false);save.setText("Только просмотр");setEditable(false);}buttons.add(cancel);buttons.add(save);footer.add(error,BorderLayout.WEST);footer.add(buttons,BorderLayout.EAST);root.add(footer,BorderLayout.SOUTH);
        if(existing!=null){kind.setSelectedItem(existing.kind());species.setSelectedItem(existing.species());size.setSelectedItem(existing.size());color.setSelectedItem(existing.color());district.setSelectedItem(existing.district());date.setText(existing.eventDate().toString());description.setText(existing.description());contact.setText(existing.contact());}
        else date.setText(LocalDate.now().toString());
        add(root);getRootPane().setDefaultButton(save);
    }
    private void addField(JPanel panel,GridBagConstraints c,int x,int y,String label,JComponent input){addField(panel,c,x,y,label,input,1);}
    private void addField(JPanel panel,GridBagConstraints c,int x,int y,String label,JComponent input,int span){
        c.gridx=x;c.gridy=y;c.gridwidth=span;c.weightx=1;JPanel box=new JPanel(new BorderLayout(0,5));box.setOpaque(false);JLabel l=new JLabel(label);l.setFont(Theme.BODY_BOLD);l.setForeground(Theme.INK);box.add(l,BorderLayout.NORTH);input.setFont(Theme.BODY);box.add(input,BorderLayout.CENTER);panel.add(box,c);c.gridwidth=1;
    }
    private void submit(){try{LocalDate parsed=LocalDate.parse(date.getText().trim());ReportInput input=new ReportInput(id,(ReportKind)kind.getSelectedItem(),(AnimalSpecies)species.getSelectedItem(),(AnimalSize)size.getSelectedItem(),(AnimalColor)color.getSelectedItem(),(District)district.getSelectedItem(),parsed,description.getText(),contact.getText());onSave.accept(input);}catch(DateTimeParseException ex){showError("Введите дату как ГГГГ-ММ-ДД, например 2026-12-02");}}
    private void setEditable(boolean value){kind.setEnabled(value);species.setEnabled(value);size.setEnabled(value);color.setEnabled(value);district.setEnabled(value);date.setEditable(value);contact.setEditable(value);description.setEditable(value);}
    public void setSubmitting(boolean value){save.setEnabled(!value);save.setText(value?"Сохраняем…":"Сохранить объявление");}
    public void showError(String text){error.setText(text);}
    public void saved(){dispose();}
}
