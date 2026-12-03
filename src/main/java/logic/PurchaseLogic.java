package logic;


import data.PresentationDAO;
import data.PurchaseDAO;
import data.UserDAO;
import entities.Presentation;
import entities.Purchase;
import entities.User;

public class PurchaseLogic {
	
	private PurchaseDAO purDao = new PurchaseDAO();
	private UserDAO userDao = new UserDAO();
	private PresentationDAO preDao = new PresentationDAO();
	


	public void addPurchase(Purchase newPur)throws Exception {
		//validaciones (las otras se hacen en el dao)

	    if (newPur.getQuantity() <= 0) {
	        throw new Exception("La cantidad de entradas debe ser mayor que cero.");
	    }
	    //si es admin hacemos que no compre entradas
	    
	    User user = userDao.search(newPur.getUser());
	    
	    if (user == null) {
	        throw new Exception("El usuario no existe.");
	    }
	    
	    if ("admin".equals(user.getRole())) {
	        throw new Exception("Una cuenta de administrador no puede comprar entradas.");
	    }
	    
	    Presentation pre = preDao.search(newPur.getPresentation());
	    
	    if (pre == null) {
	        throw new Exception("La presentación seleccionada no existe.");
	    }
	    
	    if ("Terminado".equals(pre.getStatus())) {
	        throw new Exception("No pueden comprarse entradas para una presentacion terminada.");
			
		}
	    
	    purDao.addWithCapacityCheck(newPur);
	}
	

}