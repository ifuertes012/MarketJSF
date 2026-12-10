package eredua.bean;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Seller;
import eredua.bean.FacadeBean;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("erabiltzailea")
@SessionScoped
public class ErabiltzaileBean implements Serializable {
	
	private String email;
	private String pasahitza;
	private String izena;
	
	private Seller seller;
	
	private BLFacade facadeBL;
	
	
	public ErabiltzaileBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}
	
	public String login() 
	{
		seller = facadeBL.login(email, pasahitza);
		if (seller != null) 
		{
			return "index?faces-redirect=true";
		}

	    FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email-a edota pasahitza oker daude.", null));
		return null;
	}
	public String register() 
	{
		if (!email.endsWith("@gmail.com"))
		{
		    FacesContext.getCurrentInstance().addMessage(null,
		            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email-a @gmail.com-ez amaitu behar du.", null));
			return null;
		}
		
	    if (facadeBL.register(izena, email, pasahitza) != null) 
	    {
	        return "login?faces-redirect=true";
	    }

	    FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ezin da email hori erabili.", null));
	    return null;
	}

	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}

	public Seller getSeller() {
		return seller;
	}
	public void setSeller(Seller seller) {
		this.seller = seller;
	}

	public String getPasahitza() {
		return pasahitza;
	}
	public void setPasahitza(String pass) {
		pasahitza = pass;
	}

	public String getIzena() 
	{
		if (seller != null)
		{
			izena = seller.getName();
		}
		return izena;
	}
	public void setIzena(String izen) {
		izena = izen;
	}	
}
