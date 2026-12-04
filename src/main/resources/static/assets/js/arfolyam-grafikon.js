function arfolyamGrafikon(vaszonId, cimkek, ertekek, egyseg) {
	const formatum = { minimumFractionDigits: 2, maximumFractionDigits: 2 };
	Chart.defaults.font.family = '"Open Sans", sans-serif';
	Chart.defaults.color = '#7f888f';
	new Chart(document.getElementById(vaszonId), {
		type: 'line',
		data: {
			labels: cimkek,
			datasets: [{
				label: egyseg,
				data: ertekek,
				borderColor: '#f56a6a',
				backgroundColor: '#f56a6a',
				borderWidth: 2,
				borderJoinStyle: 'round',
				borderCapStyle: 'round',
				pointRadius: ertekek.length > 60 ? 0 : 4,
				pointHoverRadius: 6,
				pointBorderColor: '#ffffff',
				pointBorderWidth: 2,
				tension: 0
			}]
		},
		options: {
			responsive: true,
			maintainAspectRatio: false,
			interaction: { mode: 'index', intersect: false },
			plugins: {
				legend: { display: false },
				tooltip: {
					callbacks: {
						label: function (elem) {
							return elem.parsed.y.toLocaleString('hu-HU', formatum) + ' Ft / ' + egyseg;
						}
					}
				}
			},
			scales: {
				x: {
					grid: { display: false },
					ticks: { maxRotation: 0, autoSkip: true }
				},
				y: {
					border: { display: false },
					grid: { color: 'rgba(210, 215, 217, 0.75)' },
					ticks: {
						callback: function (ertek) {
							return ertek.toLocaleString('hu-HU') + ' Ft';
						}
					}
				}
			}
		}
	});
}
