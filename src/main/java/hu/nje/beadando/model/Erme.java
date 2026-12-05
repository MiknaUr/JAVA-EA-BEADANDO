package hu.nje.beadando.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Erme {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Integer cimlet;
	private Double tomeg;
	private Long darab;
	private LocalDate kiadas;
	private LocalDate bevonas;

	public Erme() {
	}

	public Erme(Integer cimlet, Double tomeg, Long darab, LocalDate kiadas, LocalDate bevonas) {
		this.cimlet = cimlet;
		this.tomeg = tomeg;
		this.darab = darab;
		this.kiadas = kiadas;
		this.bevonas = bevonas;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getCimlet() {
		return cimlet;
	}

	public void setCimlet(Integer cimlet) {
		this.cimlet = cimlet;
	}

	public Double getTomeg() {
		return tomeg;
	}

	public void setTomeg(Double tomeg) {
		this.tomeg = tomeg;
	}

	public Long getDarab() {
		return darab;
	}

	public void setDarab(Long darab) {
		this.darab = darab;
	}

	public LocalDate getKiadas() {
		return kiadas;
	}

	public void setKiadas(LocalDate kiadas) {
		this.kiadas = kiadas;
	}

	public LocalDate getBevonas() {
		return bevonas;
	}

	public void setBevonas(LocalDate bevonas) {
		this.bevonas = bevonas;
	}

}
