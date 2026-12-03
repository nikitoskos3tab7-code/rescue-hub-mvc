package ru.rescuehub.controller;

import ru.rescuehub.model.MatchView;
import ru.rescuehub.service.MatchService;
import ru.rescuehub.view.*;
import javax.swing.*;
import java.util.List;

public class MatchController {
    private final MatchService service;private final MainFrame frame;private Runnable onChanged=()->{};
    public MatchController(MatchService service,MainFrame frame){this.service=service;this.frame=frame;frame.matches().setActions(this::confirm,this::reject,this::refresh);}
    public void setOnChanged(Runnable callback){onChanged=callback==null?()->{}:callback;}
    public void refresh(){frame.matches().setBusy(true);new SwingWorker<Data,Void>(){
        protected Data doInBackground()throws Exception{service.refreshAllPending();return new Data(service.pending(),service.history());}
        protected void done(){frame.matches().setBusy(false);try{Data d=get();frame.matches().setPending(d.pending);frame.matches().setHistory(d.history);}catch(Exception e){frame.matches().setMessage("Не удалось загрузить пары: "+message(e),true);}}
    }.execute();}
    public void searchFromReport(long reportId){frame.matches().setBusy(true);new SwingWorker<Data,Void>(){
        protected Data doInBackground()throws Exception{return new Data(service.findMatchesForReport(reportId),service.history());}
        protected void done(){frame.matches().setBusy(false);try{Data d=get();frame.showPage(MainFrame.Page.MATCHES);frame.matches().setPending(d.pending);frame.matches().setHistory(d.history);onChanged.run();}catch(Exception e){frame.matches().setMessage(message(e),true);}}
    }.execute();}
    private void reject(MatchView view){if(JOptionPane.showConfirmDialog(frame,"Отклонить пару №"+view.match().id()+"? Объявления останутся активными.","Отклонение совпадения",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        frame.matches().setBusy(true);new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{service.reject(view.match().id());return null;}protected void done(){try{get();frame.matches().setMessage("Кандидат отклонён. Объявления остаются активными.",false);onChanged.run();refresh();}catch(Exception e){frame.matches().setMessage(message(e),true);frame.matches().setBusy(false);}}}.execute();}
    private void confirm(MatchView view){frame.matches().setBusy(true);new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{service.confirm(view.match().id());return null;}protected void done(){try{get();frame.matches().setMessage("Пара подтверждена; оба объявления завершены.",false);onChanged.run();refresh();}catch(Exception e){frame.matches().setMessage(message(e),true);frame.matches().setBusy(false);}}}.execute();}
    private String message(Exception e){Throwable t=e;while(t.getCause()!=null)t=t.getCause();String m=t.getMessage();return m==null?"Операция не выполнена":m;}
    private record Data(List<MatchView> pending,List<MatchView> history){}
}
