package ru.rescuehub;

import ru.rescuehub.controller.*;
import ru.rescuehub.repository.*;
import ru.rescuehub.service.*;
import ru.rescuehub.view.*;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args){
        try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
        SwingUtilities.invokeLater(()->{
            new SwingWorker<Void,Void>(){
                protected Void doInBackground()throws Exception{DatabaseBootstrap.initialize();return null;}
                protected void done(){try{get();launch();}catch(Exception e){Throwable t=e;while(t.getCause()!=null)t=t.getCause();JOptionPane.showMessageDialog(null,"Не удалось подготовить локальную базу данных.\n"+t.getMessage(),"Ошибка запуска",JOptionPane.ERROR_MESSAGE);}}
            }.execute();
        });
    }
    private static void launch(){
        ReportRepository reportRepository=new ReportRepository();MatchRepository matchRepository=new MatchRepository();
        MatchService matchService=new MatchService(reportRepository,matchRepository);ReportService reportService=new ReportService(reportRepository,matchService);
        MainFrame frame=new MainFrame();MatchController matchController=new MatchController(matchService,frame);new ReportController(reportService,frame,matchController);
        frame.setVisible(true);matchController.refresh();
    }
}
