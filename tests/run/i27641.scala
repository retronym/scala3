// Methods of local traits that capture locals must still be overridable.
trait Ext { def m: Int = 0 }

object Test:
  def overrideNoCapture(k: Int) =
    trait T { def kk: Int = k }
    class C extends T { override def kk: Int = 100 }
    val t: T = new C
    t.kk

  def overrideCapturing(k: Int) =
    trait T { def kk: Int = k; def other: Int }
    class C extends T { override def kk: Int = other; def other = 100 + k }
    val t: T = new C
    t.kk

  def callThroughThis(k: Int) =
    trait T { def kk: Int = k; def viaThis: Int = kk }
    class C extends T { override def kk: Int = 100 }
    (new C).viaThis

  def overrideObjectMethod(k: Int) =
    trait T { override def toString: String = "T" + k }
    class C extends T { override def toString = "C" }
    class D extends T
    val t: T = new C
    t.toString + new D().toString

  def overrideExternalTraitMethod(k: Int) =
    trait T extends Ext { override def m: Int = k }
    class C extends T { override def m: Int = 100 }
    class D extends T
    val t: T = new C
    t.m + (new D: Ext).m

  // The override's captured variable is not in scope where the method is called.
  def overrideCapturingOutOfScope(k: Int) =
    trait T { def m: Int = k }
    def g(j: Int): T =
      trait U extends T { override def m: Int = j }
      new U {}
    g(5).m

  def traitOverridesClass(k: Int) =
    class B { def kk: Int = 1 }
    trait T extends B { override def kk: Int = k }
    class C extends T
    val b: B = new C
    b.kk

  def subTraits(j: Int, k: Int) =
    trait T { def a: Int = j }
    trait U extends T { def b: Int = k + a }
    trait V extends T { override def a: Int = j * 10 }
    class C extends U with V
    class D extends C
    val c: U = new D
    (c.a, c.b)

  def sameVarTwoTraits(k: Int) =
    trait T1 { def a: Int = k }
    trait T2 { def b: Int = k + 1 }
    class C extends T1 with T2
    val c = new C
    c.a + c.b

  def superClassImplements(k: Int) =
    trait T { def kk: Int = k }
    class B extends T
    class C extends B { override def kk: Int = super.kk + 1 }
    val t: T = new C
    t.kk

  def anonymousClass(k: Int) =
    trait T { def kk: Int = k; def copy: T = new T {} }
    val t: T = new T {}
    t.copy.kk + (new T { override def kk = 7 }).kk

  def traitInit(k: Int) =
    trait T { val v: Int = k * 2; def vv = v }
    class C extends T
    (new C).vv

  def lambdas(k: Int) =
    trait T { def f: Int => Int = x => x + k; def g = List(1, 2).map(_ + k).sum }
    class C extends T
    val c = new C
    c.f(1) + c.g

  def mutableVar(n: Int) =
    var k = n
    trait T { def kk: Int = k; def inc(): Unit = k += 1 }
    class C extends T
    val c = new C
    c.inc(); c.inc()
    (c.kk, k)

  def nestedTraits(k: Int) =
    trait T {
      trait U { def kk: Int = k }
      def mk: U = new U {}
    }
    class C extends T
    (new C).mk.kk

  def localObject(k: Int) =
    trait T { def kk: Int = k }
    object O extends T { override def kk: Int = super.kk + 1 }
    (O: T).kk

  def nestedMethods(k: Int) =
    trait T { def kk: Int = { def inner(x: Int) = x + k; inner(1) } }
    class C extends T
    (new C).kk

  def traitChain(k: Int) =
    trait T1 { def a: Int = k }
    trait T2 extends T1 { def b: Int = k + 1; override def a: Int = k * 10 + super.a }
    class C extends T2
    val c = new C
    (c.a, c.b)

  // Same-named traits capturing the same variable, inherited by one class
  def sameNameSameVar(k: Int) =
    trait T { def a: Int = k }
    type Outer = T
    def g =
      trait T { def b: Int = k + 1 }
      class C extends Outer with T
      val c = new C
      (c.a, c.b)
    g

  // Same-named traits capturing different variables of the same name
  def sameNameShadowedVar(k: Int) =
    trait T { def a: Int = k }
    type Outer = T
    def g(k: Int) =
      trait T { def b: Int = k }
      class C extends Outer with T
      val c = new C
      (c.a, c.b)
    g(k + 1)

  def sameNameSiblings(k: Int) =
    def g(k: Int) = { trait T { def a: Int = k }; class C extends T; (new C).a }
    def h(k: Int) = { trait T { def a: Int = k * 2 }; class C extends T; (new C).a }
    (g(k), h(k + 1))

  def main(args: Array[String]): Unit =
    assert(overrideNoCapture(3) == 100)
    assert(overrideCapturing(3) == 103)
    assert(callThroughThis(3) == 100)
    assert(overrideObjectMethod(3) == "CT3")
    assert(overrideExternalTraitMethod(3) == 103)
    assert(overrideCapturingOutOfScope(3) == 5)
    assert(traitOverridesClass(3) == 3)
    assert(subTraits(2, 3) == (20, 23))
    assert(sameVarTwoTraits(3) == 7)
    assert(superClassImplements(3) == 4)
    assert(anonymousClass(3) == 10)
    assert(traitInit(3) == 6)
    assert(lambdas(3) == 13)
    assert(mutableVar(3) == (5, 5))
    assert(nestedTraits(3) == 3)
    assert(localObject(3) == 4)
    assert(nestedMethods(3) == 4)
    assert(traitChain(3) == (33, 4))
    assert(sameNameSameVar(3) == (3, 4))
    assert(sameNameShadowedVar(3) == (3, 4))
    assert(sameNameSiblings(3) == (3, 8))
