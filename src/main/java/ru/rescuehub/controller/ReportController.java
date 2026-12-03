package ru.rescuehub.controller;

import ru.rescuehub.model.*;
import ru.rescuehub.service.ReportService;
import ru.rescuehub.view.*;
import javax.swing.*;
import java.sql.SQLException;
import java.util.List;

public class ReportController {
    private final ReportService service;private final MainFrame frame;private final MatchController matchController;
    public ReportController(ReportService service,MainFrame frame,MatchController matchController){this.service=service;this.frame=frame;this.matchController=matchController;matchController.setOnChanged(this::refreshAll);wire();}
    private void wire(){
        frame.reports().setActions(this::load,this::openNew,this::openExisting,this::archive,r->matchController.searchFromReport(r.id()));
        frame.dashboard().setActions(this::openNew,()->frame.showPage(MainFrame.Page.REPORTS),()->frame.showPage(MainFrame.Page.MATCHES));
        refreshAll();
    }
    public void refreshAll(){load(new ReportFilter(ReportKind.LOST,"",null,null,null,true));load(new ReportFilter(ReportKind.FOUND,"",null,null,null,true));loadStats();}
    private void load(ReportFilter filter){frame.reports().setBusy(true);new SwingWorker<List<Report>,Void>(){
        protected List<Report> doInBackground() throws Exception{return service.list(filter);}
        protected void done(){frame.reports().setBusy(false);try{frame.reports().setRows(filter.kind(),get());}catch(Exception e){frame.reports().setMessage(message(e),true);}}
    }.execute();}
    private void loadStats(){new SwingWorker<DashboardStats,Void>(){protected DashboardStats doInBackground()throws Exception{return service.stats();}protected void done(){try{frame.dashboard().setStats(get());}catch(Exception e){frame.dashboard().setMessage("Не удалось загрузить сводку: "+message(e),true);}}}.execute();}
    private void openNew(){openForm(null);}
    private void openExisting(Report report){openForm(report);}
    private void openForm(Report report){ReportForm form=new ReportForm(frame,report,input->save(formHolder[0],input));formHolder[0]=form;form.setVisible(true);}
    private final ReportForm[] formHolder=new ReportForm[1];
    private void save(ReportForm form,ReportInput input){form.setSubmitting(true);new SwingWorker<Report,Void>(){
        protected Report doInBackground()throws Exception{return input.id()==null?service.create(input):service.update(input);}
        protected void done(){form.setSubmitting(false);try{get();form.saved();frame.dashboard().setMessage("Объявление сохранено",false);refreshAll();matchController.refresh();}catch(Exception e){form.showError(message(e));}}
    }.execute();}
    private void archive(Report report){if(report.status()!=ReportStatus.OPEN){frame.reports().setMessage("Архивировать можно только активное объявление",true);return;}
        if(JOptionPane.showConfirmDialog(frame,"Архивировать объявление №"+report.id()+"? Ожидающие совпадения будут отклонены.","Архивирование",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        frame.reports().setBusy(true);new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{service.archive(report.id());return null;}protected void done(){frame.reports().setBusy(false);try{get();frame.reports().setMessage("Объявление перемещено в архив",false);refreshAll();matchController.refresh();}catch(Exception e){frame.reports().setMessage(message(e),true);}}}.execute();
    }
    private String message(Exception e){Throwable t=e;while(t.getCause()!=null)t=t.getCause();String m=t.getMessage();return m==null?"Операция не выполнена":m;}
}
