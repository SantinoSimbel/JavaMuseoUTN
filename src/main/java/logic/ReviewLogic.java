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
		
		reviews = dao.searchByPresentation(pre);
		
		reviews.sort(Comparator.comparing(Review::getDateTime).reversed());
		return reviews;
	}
	
	
	public void addReview(Review rev, int idPre, int idUser) throws Exception{
		
		Presentation pre = new Presentation();
		pre.setId(idPre);
		pre = logPre.getPresentation(pre);
		
		if (!"Terminado".equals(pre.getStatus())) {
    		throw new Exception("No es posible realizar reseñas a presentaciones no terminadas.");
		}
		
		User u = new User();
		u.setId(idUser);
		
		Purchase pur = new Purchase();
		pur.setUser(u);
		pur.setPresentation(pre);
		
		if (purDao.searchByUserAndPresentation(pur) == null) {
    		throw new Exception("No es posible realizar reseñas si no ha participado de la presentación (realizando una compra).");
		}
		
		if (!(rev.getScore() >= 0 && rev.getScore() <= 5)) { //utilizamos esta logica por si llega con valor NaN
    		throw new Exception("El puntaje no se encuentra en el rango valido");
		}
		
		rev.setDateTime(LocalDateTime.now());
		rev.setUser(u);
		dao.add(rev, pre);

		
	}
	
	
	
	
	public void updateReview(Review rev, int idPre, int idUser) throws Exception {
		
		if (!(rev.getScore() >= 0 && rev.getScore() <= 5)) { //utilizamos esta logica por si llega con valor NaN
			throw new Exception("El puntaje no se encuentra en el rango valido");
		}
		
		Presentation pre = new Presentation();
		pre.setId(idPre);
		
		User u = new User();
		u.setId(idUser);		
		rev.setUser(u);
		rev.setDateTime(LocalDateTime.now());

		dao.update(rev, pre);
	}

	
	
	public void deleteReview(int usrId, int preId) throws Exception {
		
		
		Presentation pre = new Presentation();
		pre.setId(preId);
		
		User usr = new User();
		usr.setId(usrId);
		
		Review rev = new Review();
		rev.setUser(usr);

		dao.delete(rev, pre);
	}

}
