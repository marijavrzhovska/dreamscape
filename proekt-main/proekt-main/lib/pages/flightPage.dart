import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/api_service.dart';
import '../widgets/logo.dart';
import '../providers/travelFormProvider.dart';
import '../providers/guestSelectorProvider.dart';
import '../providers/tabProvider.dart';
import '../flights.dart';
import 'homePage.dart';

class FlightPage extends StatefulWidget {
  const FlightPage({super.key});

  @override
  State<FlightPage> createState() => _FlightPageState();
}

class _FlightPageState extends State<FlightPage> {
  List<Flight> flights = [];
  bool isLoading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    _loadFlights();
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    _loadFlights();
  }

  Future<void> _loadFlights() async {
    final provider = Provider.of<TravelFormProvider>(context, listen: false);

    String depIata = HomePage.usaAirports[provider.fromPlace] ?? "";
    String arrIata = HomePage.usaAirports[provider.toPlace] ?? "";
    DateTime? selectedDate = provider.startDate;

    if (depIata.isNotEmpty && arrIata.isNotEmpty && selectedDate != null) {
      try {
        final results = await ApiService.getFilteredFlights(
          depIata: depIata,
          arrIata: arrIata,
          date: selectedDate,
        );

        if (mounted) {
          setState(() {
            flights = results;
            isLoading = false;
            error = null;
          });
        }
      } catch (e) {
        if (mounted) {
          setState(() {
            error = e.toString();
            isLoading = false;
          });
        }
      }
    } else {
      if (mounted) {
        setState(() {
          isLoading = false;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final provider = Provider.of<TravelFormProvider>(context);
    final guestSel = Provider.of<GuestSelectorProvider>(context);
    final totalTickets = provider.seniorCount + provider.adultCount + provider.childCount;

    return Scaffold(
      backgroundColor: Colors.blue[200],
      appBar: AppBar(
        backgroundColor: Colors.transparent,
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.arrow_back, color: Colors.white, size: 28),
          onPressed: () => Provider.of<TabProvider>(context, listen: false).setIndex(0),
        ),
        actions: [
          IconButton(
            icon: const Icon(Icons.refresh, color: Colors.white),
            onPressed: () {
              setState(() => isLoading = true);
              _loadFlights();
            },
          )
        ],
      ),
      body: Column(
        children: [
          const LogoWidget(),
          const SizedBox(height: 10),
          const Text(
            'Available Flights',
            style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold, color: Colors.white),
          ),
          const SizedBox(height: 15),

          Expanded(
            child: isLoading
                ? const Center(child: CircularProgressIndicator(color: Colors.white))
                : error != null
                ? _errorView()
                : flights.isEmpty
                ? const Center(child: Text('No flights found.', style: TextStyle(color: Colors.white, fontSize: 18)))
                : GridView.builder(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 2,
                crossAxisSpacing: 12,
                mainAxisSpacing: 12,
                childAspectRatio: 1.1, // Ова го прави квадратот покомпактен
              ),
              itemCount: flights.length,
              itemBuilder: (context, index) {
                return FlightGridCard(
                  flight: flights[index],
                  canBook: totalTickets > 0,
                  onBook: () {
                    provider.setFlightPrice(flights[index].basePrice * totalTickets);
                    Provider.of<TabProvider>(context, listen: false).setIndex(2);
                  },
                );
              },
            ),
          ),

          const SizedBox(height: 10),
          _buildGuestSelector(context, provider, guestSel),
          const SizedBox(height: 20),
        ],
      ),
    );
  }

  Widget _errorView() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const Icon(Icons.error_outline, color: Colors.white, size: 40),
          Padding(
            padding: const EdgeInsets.all(16.0),
            child: Text(error!, style: const TextStyle(color: Colors.white), textAlign: TextAlign.center),
          ),
          ElevatedButton(
              style: ElevatedButton.styleFrom(backgroundColor: Colors.white, foregroundColor: Colors.blue),
              onPressed: _loadFlights,
              child: const Text("Retry")
          )
        ],
      ),
    );
  }

  Widget _buildGuestSelector(BuildContext context, TravelFormProvider provider, GuestSelectorProvider guestSel) {
    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 12),
      padding: const EdgeInsets.symmetric(vertical: 8),
      decoration: BoxDecoration(
        color: Colors.white.withOpacity(0.2),
        borderRadius: BorderRadius.circular(20),
      ),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        child: Row(
          children: [
            _pill(context, guestSel, 0, "Senior", provider.seniorCount,
                    () => provider.setSeniorCount(provider.seniorCount + 1),
                    () => provider.setSeniorCount(provider.seniorCount - 1),
                Colors.deepPurple, Icons.elderly),
            _pill(context, guestSel, 1, "Adult", provider.adultCount,
                    () => provider.setAdultCount(provider.adultCount + 1),
                    () => provider.setAdultCount(provider.adultCount - 1),
                Colors.blue[900]!, Icons.person),
            _pill(context, guestSel, 2, "Child", provider.childCount,
                    () => provider.setChildCount(provider.childCount + 1),
                    () => provider.setChildCount(provider.childCount - 1),
                Colors.orange[800]!, Icons.child_care),
          ],
        ),
      ),
    );
  }

  Widget _pill(BuildContext context, GuestSelectorProvider guestSel, int idx, String label, int value, VoidCallback add, VoidCallback remove, Color color, IconData icon) {
    final bool selected = guestSel.selected == idx;
    return GestureDetector(
      onTap: () => guestSel.setSelected(idx),
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 200),
        margin: const EdgeInsets.symmetric(horizontal: 6),
        padding: const EdgeInsets.all(8),
        decoration: BoxDecoration(
          color: selected ? Colors.white : Colors.white.withOpacity(0.5),
          borderRadius: BorderRadius.circular(15),
        ),
        child: Row(
          children: [
            Icon(icon, color: color, size: 20),
            const SizedBox(width: 5),
            Text(label, style: TextStyle(color: color, fontWeight: FontWeight.bold)),
            const SizedBox(width: 8),
            GestureDetector(onTap: value > 0 ? remove : null, child: Icon(Icons.remove_circle, color: value > 0 ? Colors.red : Colors.grey, size: 22)),
            Text(' $value ', style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
            GestureDetector(onTap: add, child: const Icon(Icons.add_circle, color: Colors.green, size: 22)),
          ],
        ),
      ),
    );
  }
}

class FlightGridCard extends StatelessWidget {
  final Flight flight;
  final bool canBook;
  final VoidCallback onBook;

  const FlightGridCard({required this.flight, required this.canBook, required this.onBook, super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(20),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withOpacity(0.08),
            blurRadius: 10,
            offset: const Offset(0, 4),
          )
        ],
      ),
      child: Column(
        children: [
          // Горна секција: Аеродроми
          Padding(
            padding: const EdgeInsets.fromLTRB(12, 12, 12, 8),
            child: Column(
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(flight.departureAirportIata, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w900, color: Colors.blueAccent)),
                    const Icon(Icons.flight_takeoff, size: 16, color: Colors.blueAccent),
                    Text(flight.arrivalAirportIata, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w900, color: Colors.blueAccent)),
                  ],
                ),
                const SizedBox(height: 2),
                Text(
                  flight.flightDate.length >= 10 ? flight.flightDate.substring(5, 10) : flight.flightDate,
                  style: TextStyle(fontSize: 11, color: Colors.grey[500], fontWeight: FontWeight.bold),
                ),
              ],
            ),
          ),

          const Divider(height: 1, thickness: 0.5),

          // Средна секција: Цена
          Expanded(
            child: Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    '\$${flight.basePrice.toStringAsFixed(0)}',
                    style: const TextStyle(
                      fontSize: 24,
                      fontWeight: FontWeight.w900,
                      color: Colors.pinkAccent,
                      letterSpacing: -1,
                    ),
                  ),
                  if (flight.airlineName.isNotEmpty)
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 8.0),
                      child: Text(
                        flight.airlineName.toUpperCase(),
                        style: const TextStyle(fontSize: 9, color: Colors.blueGrey, letterSpacing: 0.5),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ),
                ],
              ),
            ),
          ),

          // Копче BOOK NOW
          InkWell(
            onTap: canBook ? onBook : null,
            borderRadius: const BorderRadius.only(bottomLeft: Radius.circular(20), bottomRight: Radius.circular(20)),
            child: Container(
              width: double.infinity,
              padding: const EdgeInsets.symmetric(vertical: 10),
              decoration: BoxDecoration(
                color: canBook ? Colors.blueAccent : Colors.grey[300],
                borderRadius: const BorderRadius.only(
                  bottomLeft: Radius.circular(20),
                  bottomRight: Radius.circular(20),
                ),
              ),
              child: const Text(
                'BOOK NOW',
                textAlign: TextAlign.center,
                style: TextStyle(
                  color: Colors.white,
                  fontWeight: FontWeight.w800,
                  fontSize: 11,
                  letterSpacing: 1,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}