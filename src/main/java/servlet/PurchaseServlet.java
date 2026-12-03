package servlet;

import java.io.IOException;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import logic.PresentationLogic;
import data.PurchaseDAO;
import entities.Presentation;
import entities.Purchase;
import entities.UserSessionDTO;
import logic.PurchaseLogic;

/**
 * Servlet implementation class PurchaseServlet
 */
@WebServlet("/PurchaseServlet")
public class PurchaseServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public PurchaseServlet() {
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
		case "buy":
			purchasePresentation(request, response);
			break;
		}
	}

	
	public void purchasePresentation(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		HttpSession session = request.getSession(false);
	    UserSessionDTO userDTO = (UserSessionDTO) session.getAttribute("user");   
	    
		Purchase newPur = new Purchase();
		
		newPur.setUserId(userDTO.getId());
		
		PurchaseLogic logic = new PurchaseLogic();
		
		try {
			newPur.setPresentationId(Integer.parseInt(request.getParameter("presentationId")));
			//quantity son las nuevas entradas que va a comprar
			newPur.setQuantity(Integer.parseInt(request.getParameter("quantity")));
			
			
			logic.addPurchase(newPur);
			
			 
		} catch (Exception e) {
			String msg;
			
			if (e instanceof NumberFormatException) {
				msg = "El id de presentacion o la cantidad no son datos numericos validos.";
			} else {
				//mensaje desde donde se origino el error
				msg = e.getMessage(); 
			}
			
			//buscamos los datos necesarios para que details se vuelva a rellenar bien
			PresentationLogic preLogic = new PresentationLogic();
			Presentation pre = new Presentation();
			pre.setId(newPur.getPresentationId());

			PurchaseDAO purDAO = new PurchaseDAO();
			Purchase pur  = new Purchase();
			
			pur.setUserId(userDTO.getId());
			pur.setPresentationId(pre.getId());
			
			try {
				pre = preLogic.getPresentation(pre);
				pur = purDAO.searchByUserAndPresentation(pur);
				
			} catch (Exception e2) {
				// si falla la recarga de datos, seguimos igual para mostrar el error original de la compra
			}
			
			// si id de presentación es invalido o inexistente volvemos al listado con el error
			if (pre == null || pre.getStatus() == null) {
				//session para no volver a buscar todos los datos necesarios para mostar la userList
				session.setAttribute("purchaseErrorMessage", msg);
				response.sendRedirect("PresentationServlet?operation=userList");
				return;
			}
			
			request.setAttribute("onePresentation", pre);
			request.setAttribute("onePurchase", pur);
			request.setAttribute("purchaseErrorMessage", msg);
			request.setAttribute("from", request.getParameter("from"));

			request.getRequestDispatcher("/WEB-INF/presentation/detail.jsp").forward(request,response);
			return;
		}
	
		response.sendRedirect("PresentationServlet?operation=userList");

	}
	
}

