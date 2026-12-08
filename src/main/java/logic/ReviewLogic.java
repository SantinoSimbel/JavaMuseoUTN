package logic;

import java.time.*;
import java.util.LinkedList;
import java.util.Comparator;
import entities.Review;
import entities.User;
import entities.Presentation;
import entities.Purchase;
import data.PurchaseDAO;
import data.ReviewDAO;

public class ReviewLogic {
	
	private PresentationLogic logPre = new PresentationLogic();
	private PurchaseDAO purDao = new PurchaseDAO();
	private ReviewDAO dao = new ReviewDAO();
	
	
	public LinkedList<Review> searchReviews(Presentation pre) throws Exception{
		LinkedList<Review> reviews = new LinkedList<Review>();
		
		if ("Terminado".equals(pre.getStatus())) {
			
			reviews = dao.searchByPresentation(pre);
			reviews.sort(Comparator.comparing(Review::getDateTime).reversed());	
		}
		
		return reviews;
	}
	
	
	public void addReview(Review rev) throws Exception{
		
		
		Presentation pre = logPre.getPresentation(rev.getPresentation());
		
		if (!"Terminado".equals(pre.getStatus())) {
    		throw new Exception("No es posible realizar reseñas a presentaciones no terminadas.");
		}
		
		
		Purchase pur = new Purchase();
		pur.setUser(rev.getUser());
		pur.setPresentation(pre);
		
		if (purDao.searchByUserAndPresentation(pur) == null) {
    		throw new Exception("No es posible realizar reseñas si no ha participado de la presentación (realizando una compra).");
		}
		
		if (!(rev.getScore() >= 0 && rev.getScore() <= 5)) { //utilizamos esta logica por si llega con valor NaN
    		throw new Exception("El puntaje no se encuentra en el rango valido");
		}
		
		rev.setDateTime(LocalDateTime.now());
		dao.add(rev);

		
	}
	
	
	
	
	public void updateReview(Review rev) throws Exception {
		
		if (!(rev.getScore() >= 0 && rev.getScore() <= 5)) { //utilizamos esta logica por si llega con valor NaN
			throw new Exception("El puntaje no se encuentra en el rango valido");
		}
		
		rev.setDateTime(LocalDateTime.now());
		dao.update(rev);
	}

	


}
