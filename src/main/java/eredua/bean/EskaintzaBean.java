package eredua.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.ParseException;
import java.text.SimpleDateFormat;

import businessLogic.BLFacade;
import configuration.UtilDate;
import domain.Sale;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.*;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import eredua.bean.*;


@Named("eskaintza")
@SessionScoped
public class EskaintzaBean implements Serializable {
	
	private String izena;
	private String deskribapena;
	private float prezioa;
	private int egoera;
	private String egoeraDesk;
	private String data;
	private String email;
	private Part argazkia;
	private String fileName;
	
	private List<String> egoerak = new ArrayList();
	
	private BLFacade facadeBL;
	private List<Sale> eskaintzak = new ArrayList();
	private String bilatu = "";
	
	private Sale eskaintza;
	
	@Inject
	private ErabiltzaileBean erabBean;
	
	public EskaintzaBean()
	{
		facadeBL = FacadeBean.getBusinessLogic();
		egoerak.add("Berria");
		egoerak.add("Erabilita");
		egoerak.add("Oso erabilita");
	}
	
	File argazkiaFileBihurtu() throws IOException
	{
		String izena = argazkia.getSubmittedFileName();

		File file = File.createTempFile("upload_", "_" + izena);

		try (InputStream input = argazkia.getInputStream()) {
		    Files.copy(input, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		return file;
	}

	public String datuakBorratu()
	{
		izena = "";
		deskribapena = "";
		prezioa = 0;
		egoera = 1;
		data = null;
		
		return "eskaintzaSortu?faces-redirect=true";
	}
	public String eskaintzakBilatu()
	{
		kontsultatuEskaintzak();
		return "eskaintzakKontsultatu?faces-redirect=true";
	}
	public String prezioakBilatu()
	{
		kontsultatuEskaintzak();
		return "prezioak?faces-redirect=true";
	}
	
	
	
	public void sortuEskaintza() {
		
		if (prezioa <= 0)
		{
		    FacesContext.getCurrentInstance().addMessage(null,
		            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Prezio positiboa izan behar da!", null));
			return;
		}
		try {
			SimpleDateFormat formatu = new SimpleDateFormat("yyyy-MM-dd");
			Date date = UtilDate.trim(formatu.parse(data));
			System.out.println(argazkia == null ? "argazki null da" : argazkia.toString());

			facadeBL = FacadeBean.getBusinessLogic();
			Sale sale = facadeBL.createSale(izena, deskribapena, egoera, prezioa,
					date, erabBean.getEmail(), argazkiaFileBihurtu());

			if (sale != null) {
				System.out.println("Eskaintza sortu egin da");
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Eskaintza sortua", null));
			} else {
				System.out.println("Eskaintza ez da sortu");
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Eskaintzaren datu bat oker dago", null));
			}

		} catch (ParseException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Data ez da baliozkoa.", null));
			e.printStackTrace();
		} catch (ParamNullException | MustBeLaterThanTodayException | SaleAlreadyExistException e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
			e.printStackTrace();
		}catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
			e.printStackTrace();
		}
	}
	
	public List<Sale> kontsultatuEskaintzak() {
		//facadeBL = FacadeBean.getBusinessLogic();
		return eskaintzak = facadeBL.getSales(bilatu);
	}
	
	public List<Sale> kontsultatuPrezioak() {

		if (bilatu == "")
		{
			return kontsultatuEskaintzak();
		}
		
		try
		{
			float prez = Float.parseFloat(bilatu);
			if (prez <= 0f)
			{
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Sartutako balioa zenbaki positibo bat izan behar du!", null));
				return kontsultatuEskaintzak();
			}
			return eskaintzak = facadeBL.getSalesByPrice(prez);
		}
		catch (NumberFormatException e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Sartutako balioa zenbaki bat izan behar du!", null));
		}
		return kontsultatuEskaintzak();
	}
	
	public String kontsultatuEskaintza(Integer saleNum)
	{
		System.out.println("eskaintza kontsultatu: " + saleNum);
		
		eskaintza = facadeBL.getSale(saleNum);
		if (eskaintza == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Ez da aurkitu eskaintza datu basean.", null));
			return null;
		}
		
		izena = eskaintza.getTitle();
		deskribapena = eskaintza.getDescription();
		prezioa = eskaintza.getPrice();
		egoera = eskaintza.getStatus();
		egoeraDesk = egoerak.get(egoera - 1);
		data = eskaintza.getPublicationDate().toString();
		email = eskaintza.getSeller().getEmail();
		fileName = eskaintza.getFile();
		return "eskaintza?faces-redirect=true";
	}
	
	public String getIzena() {
		return izena;
	}
	public void setIzena(String izena) {
		this.izena = izena;
	}

	public String getDeskribapena() {
		return deskribapena;
	}
	public void setDeskribapena(String deskribapena) {
		this.deskribapena = deskribapena;
	}

	public float getPrezioa() {
		return prezioa;
	}
	public void setPrezioa(float prezioa) {
		this.prezioa = prezioa;
	}

	public int getEgoera() {
		return egoera;
	}
	public void setEgoera(int egoera) {
		this.egoera = egoera;
	}

	public String getData() {
		return data;
	}
	public void setData(String data) {
		this.data = data;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}
	
	public String getEmail() {
		return email;
	}
	public void setEmail(String b) {
		this.email = b;
	}
	
	public String getBilatu() {
		return bilatu;
	}
	public void setBilatu(String b) {
		bilatu = b;
	}
	
	public Part getArgazkia() {
		return argazkia;
	}
	public void setArgazkia(Part a) {
		argazkia = a;
	}
	
	public String getEgoeraDesk() {
		return egoeraDesk;
	}
	public void setEgoeraDesk(String egoeraD) {
		egoeraDesk = egoeraD;
	}
	
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String f) {
		fileName = f;
	}

}