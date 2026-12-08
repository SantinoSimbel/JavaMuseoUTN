package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import entities.Presentation;
import entities.Review;
import entities.User;
import entities.UserSessionDTO;
import logic.ReviewLogic;
import data.ReviewDAO;



/**
 * Servlet implementation class ReviewServlet
 */
@WebServlet("/ReviewServlet")
public class ReviewServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ReviewServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
	}

	
	
	
	
	
	
	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");
		
		String operation = request.getParameter("operation");
		
		switch (operation) {
		case "add":
			addReview(request, response);
			break;
		case "update":
			updateReview(request, response);
			break;
		case "delete":
			deleteReview(request, response);
			break;
		}
	}
	

	
	
	
	
	//ADD
	public void addReview(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		UserSessionDTO userDTO = (UserSessionDTO) session.getAttribute("user");
		int idPre = 0;
		
		String from = request.getParameter("from");
		String extraFrom = (from != null && !from.isEmpty()) ? "&from=" + from : "";

		try {
			idPre = Integer.parseInt(request.getParameter("presentationId"));
			Presentation pre = new Presentation();
			pre.setId(idPre);
			
			User u = new User();
			u.setId(userDTO.getId());
			
			Review newRev = new Review();
			newRev.setPresentation(pre);
			newRev.setUser(u);
			
			newRev.setScore(Double.parseDouble(request.getParameter("score")));
			newRev.setContent(request.getParameter("content"));

			ReviewLogic log = new ReviewLogic();
			log.addReview(newRev);

		} catch (NumberFormatException e) {
			session.setAttribute("reviewErrorMessage", "Se ha detectado un valor numérico no válido.");

		} catch (Exception e) {
			session.setAttribute("reviewErrorMessage", e.getMessage());
		}
		
		response.sendRedirect("PresentationServlet?operation=detail&id=" + idPre +extraFrom);
	}


	
	
	
	
	//UPDATE
	public void updateReview(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		UserSessionDTO userDTO = (UserSessionDTO) session.getAttribute("user");
		int idPre = 0;
		
		String from = request.getParameter("from");
		String extraFrom = (from != null && !from.isEmpty()) ? "&from=" + from : "";

		try {
			idPre = Integer.parseInt(request.getParameter("presentationId"));
			Presentation pre = new Presentation();
			pre.setId(idPre);
			
			User u = new User();
			u.setId(userDTO.getId());
			
			Review updRev = new Review();
			updRev.setPresentation(pre);
			updRev.setUser(u);

			updRev.setScore(Double.parseDouble(request.getParameter("score")));
			updRev.setContent(request.getParameter("content"));

			ReviewLogic log = new ReviewLogic();
			log.updateReview(updRev);



		} catch (NumberFormatException e) {
			session.setAttribute("reviewErrorMessage", "Se ha detectado un valor numérico no válido.");

		} catch (Exception e) {
			session.setAttribute("reviewErrorMessage", e.getMessage());
		}

		response.sendRedirect("PresentationServlet?operation=detail&id=" + idPre + extraFrom);
	}

	
	
	
	
	

	//DELETE
	public void deleteReview(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		UserSessionDTO userDTO = (UserSessionDTO) session.getAttribute("user");
		int idPre = 0;
		
		String from = request.getParameter("from");
		String extraFrom = (from != null && !from.isEmpty()) ? "&from=" + from : "";

		try {
			idPre = Integer.parseInt(request.getParameter("presentationId"));
			Presentation pre = new Presentation();
			pre.setId(idPre);
			
			User u = new User();
			u.setId(userDTO.getId());
			
			Review rev = new Review();
			rev.setPresentation(pre);
			rev.setUser(u);
			
			ReviewDAO dao = new ReviewDAO();
			dao.delete(rev);

		} catch (NumberFormatException e) {
			session.setAttribute("reviewErrorMessage", "El id de la presentación no es válido.");

		} catch (Exception e) {
			session.setAttribute("reviewErrorMessage", e.getMessage());
		}

		response.sendRedirect("PresentationServlet?operation=detail&id=" + idPre + extraFrom);
	}

}
