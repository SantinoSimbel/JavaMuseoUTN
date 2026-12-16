package logic;

import data.PresentationDAO;
import data.PurchaseDAO;
import entities.Presentation;
import entities.Purchase;

import java.time.*;
import java.util.Comparator;
import java.util.LinkedList;

public class PresentationLogic extends EventLogic {

	
	private PresentationDAO dao = new PresentationDAO();
	private PurchaseDAO purDao = new PurchaseDAO();
	
	
	//get presentations
	public LinkedList<Presentation> getPresentations(String status, String operation) throws Exception {
		LinkedList<Presentation> presentations = dao.list();
		for (Presentation pre : presentations) {
			pre.updateStatus();
			daoEv.update(pre);
		}		
		LinkedList<Presentation> filtered = new LinkedList<>();

		
		if (status == null || status.isEmpty()) {
			presentations.sort(Comparator.<Presentation>comparingInt(p -> getPriority(p, operation)).thenComparing(Presentation::getDay));
			
			filtered = presentations;
			
		} else {
			for (Presentation ex  : presentations) {
				if (ex.getStatus().equals(status)) {
					filtered.add(ex);
				} 	
			}
			filtered.sort(Comparator.comparing(Presentation::getDay));
		} 
		
		return filtered;
	}
	

	
	
	
	//get one
	public Presentation getPresentation(Presentation pre) throws Exception  {
		
		Presentation found = dao.search(pre);
		
	   	if (found == null) {
    		throw new Exception("No existe ninguna presentación con ese id.");
    	}

	   	found.updateStatus();
		return found;
	} 
	
	
	
	
	
	//add presentation
	public void addPresentation(Presentation newPresentation) throws Exception{
		
		//validaciones
		if (newPresentation.getDay().isBefore(LocalDate.now()) || newPresentation.getDay().equals(LocalDate.now())){
			throw new Exception("La fecha debe ser superior al día de hoy.");
		}
		if (newPresentation.getCapacity() <= 0){
			throw new Exception("Los cupos no pueden ser menor o igual a 0.");
		}
		if (newPresentation.getPrice().intValue() <= 0.00){
			throw new Exception("El precio no puede ser menor o igual a 0.");
		}
		
		super.validationEvent(newPresentation);
		daoEv.add(newPresentation);
		dao.add(newPresentation);
	}
	
	
	
	
	
	//update presentation
	public void updatePresentation(Presentation newPresentation) throws Exception{

		//validaciones
		canUpdate(getPresentation(newPresentation));
		validationEvent(newPresentation);
		
		if (newPresentation.getDay().isBefore(LocalDate.now()) || newPresentation.getDay().equals(LocalDate.now())){
			throw new Exception("La fecha debe ser superior al día de hoy.");
		}
		if (newPresentation.getCapacity() <= 0){
			throw new Exception("Los cupos no pueden ser menor o igual a 0.");
		}
		if (newPresentation.getPrice().intValue() <= 0.00){
			throw new Exception("El precio no puede ser menor o igual a 0.");
		}
		
		//nuevo cupo no puede ser menor que las entradas ya vendidas:
		LinkedList<Purchase> purchases = purDao.searchAllByPresentation(newPresentation);
		
		int ticketsSold = 0;
		
		for (Purchase pur : purchases) {
			ticketsSold += pur.getQuantity();
		}
		
		if (newPresentation.getCapacity() < ticketsSold) {
			throw new Exception("El cupo no puede ser menor a la cantidad de entradas ya vendidas: " + ticketsSold);
		}
		
		daoEv.update(newPresentation);		
		dao.update(newPresentation);
	}
	
	
	
	
	
	//delete presentations
	public void deletePresentation(Presentation delPre) throws Exception {

		//comprobamos si existe
		Presentation exist = getPresentation(delPre);
		
		canDelete(exist);
		
		//si la presentacion tiene compras no borrar
		if (!purDao.searchAllByPresentation(exist).isEmpty()){
			throw new Exception("No puede borrarse la presentacion porque tiene compras asociadas.");
		}
		
		//si no tiene, borrar
		dao.delete(exist);
		daoEv.delete(exist);
	}
	
	

	
}
